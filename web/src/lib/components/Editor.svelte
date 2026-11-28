<script lang="ts">
  import { tick } from 'svelte';
  import { fetchPad, savePad } from '../api/client';
  import { subscribeToPadStream } from '../api/sse';
  import ThemeToggle from './ThemeToggle.svelte';

  interface Props {
    slug: string;
    onBackHome: () => void;
  }

  let { slug, onBackHome }: Props = $props();

  type SyncStatus = 'carregando' | 'salvo' | 'salvando' | 'reconectando' | 'conflito' | 'erro';

  const MAX_CHARS = 200_000;
  const DEBOUNCE_MS = 500;

  let content = $state('');
  let version = $state<number | null>(null);
  let status = $state<SyncStatus>('carregando');
  let errorDetail = $state('');
  let hasPendingLocalChanges = $state(false);
  let conflictData = $state<{ serverVersion: number; serverContent: string } | null>(null);

  let textareaEl = $state<HTMLTextAreaElement | null>(null);
  let debounceTimer: ReturnType<typeof setTimeout> | null = null;
  let saveInFlight = false;
  let queuedSaveAfterFlight = false;

  let statusLabel = $derived.by(() => {
    switch (status) {
      case 'carregando':
        return 'Carregando…';
      case 'salvando':
        return 'Salvando…';
      case 'salvo':
        return 'Salvo';
      case 'reconectando':
        return 'Reconectando…';
      case 'conflito':
        return 'Conflito';
      case 'erro':
        return errorDetail || 'Erro';
    }
  });

  function clearDebounce() {
    if (debounceTimer !== null) {
      clearTimeout(debounceTimer);
      debounceTimer = null;
    }
  }

  function handleInput() {
    hasPendingLocalChanges = true;
    if (errorDetail) {
      errorDetail = '';
    }
    if (!conflictData) {
      status = 'salvando';
    }

    clearDebounce();
    debounceTimer = setTimeout(() => {
      void performSave();
    }, DEBOUNCE_MS);
  }

  function handleKeyDown(event: KeyboardEvent) {
    if ((event.ctrlKey || event.metaKey) && event.key.toLowerCase() === 's') {
      event.preventDefault();
      clearDebounce();
      void performSave();
    }
  }

  async function performSave() {
    if (conflictData) {
      return;
    }
    if (content.length > MAX_CHARS) {
      status = 'erro';
      errorDetail = 'Limite de 200 KB excedido';
      return;
    }
    if (saveInFlight) {
      queuedSaveAfterFlight = true;
      return;
    }

    saveInFlight = true;
    status = 'salvando';
    const snapshotToSave = content;

    try {
      const result = await savePad(slug, snapshotToSave, version);

      if (result.status === 'ok') {
        version = result.pad.version;
        if (content === snapshotToSave) {
          hasPendingLocalChanges = false;
          status = 'salvo';
        } else {
          queuedSaveAfterFlight = true;
        }
      } else if (result.status === 'conflict') {
        conflictData = {
          serverVersion: result.currentVersion,
          serverContent: result.currentContent
        };
        status = 'conflito';
      } else if (result.status === 'too_large') {
        status = 'erro';
        errorDetail = 'Limite de 200 KB excedido';
      } else if (result.status === 'rate_limited') {
        status = 'erro';
        errorDetail = `Aguarde ${result.retryAfter}s para salvar`;
      } else {
        status = 'erro';
        errorDetail = result.detail;
      }
    } finally {
      saveInFlight = false;
      if (queuedSaveAfterFlight && !conflictData) {
        queuedSaveAfterFlight = false;
        clearDebounce();
        debounceTimer = setTimeout(() => {
          void performSave();
        }, DEBOUNCE_MS);
      }
    }
  }

  async function applyRemoteTextPreservingCursor(newText: string, newVersion: number) {
    const el = textareaEl;
    const start = el ? el.selectionStart : 0;
    const end = el ? el.selectionEnd : 0;
    const hadFocus = el && document.activeElement === el;

    content = newText;
    version = newVersion;
    hasPendingLocalChanges = false;
    status = 'salvo';

    if (hadFocus && el) {
      await tick();
      const clampedStart = Math.min(start, newText.length);
      const clampedEnd = Math.min(end, newText.length);
      el.setSelectionRange(clampedStart, clampedEnd);
    }
  }

  function acceptServerVersion() {
    if (!conflictData) return;
    clearDebounce();
    const { serverContent, serverVersion } = conflictData;
    conflictData = null;
    content = serverContent;
    version = serverVersion;
    hasPendingLocalChanges = false;
    status = 'salvo';
  }

  function keepMyVersion() {
    if (!conflictData) return;
    clearDebounce();
    version = conflictData.serverVersion;
    conflictData = null;
    hasPendingLocalChanges = true;
    void performSave();
  }

  $effect(() => {
    const activeSlug = slug;
    let cancelled = false;

    content = '';
    version = null;
    status = 'carregando';
    errorDetail = '';
    hasPendingLocalChanges = false;
    conflictData = null;
    clearDebounce();

    (async () => {
      const result = await fetchPad(activeSlug);
      if (cancelled) return;

      if (result.status === 'ok') {
        content = result.pad.content ?? '';
        version = result.pad.version;
        status = 'salvo';
      } else if (result.status === 'not_found') {
        content = '';
        version = null;
        status = 'salvo';
      } else {
        status = 'erro';
        errorDetail = result.detail;
      }

      await tick();
      textareaEl?.focus();
    })();

    const unsubscribe = subscribeToPadStream(activeSlug, {
      onOpen: () => {
        if (!cancelled && status === 'reconectando') {
          status = hasPendingLocalChanges ? 'salvando' : 'salvo';
        }
      },
      onRemoteUpdate: (evt) => {
        if (cancelled) return;
        const remoteContent = evt.content ?? '';

        if (!hasPendingLocalChanges && !conflictData) {
          void applyRemoteTextPreservingCursor(remoteContent, evt.version);
        } else if (remoteContent !== content) {
          conflictData = {
            serverVersion: evt.version,
            serverContent: remoteContent
          };
          status = 'conflito';
        } else {
          version = evt.version;
          hasPendingLocalChanges = false;
          conflictData = null;
          status = 'salvo';
        }
      },
      onError: () => {
        if (!cancelled && status !== 'conflito' && status !== 'erro') {
          status = 'reconectando';
        }
      }
    });

    return () => {
      cancelled = true;
      clearDebounce();
      unsubscribe();
    };
  });
</script>

<div class="editor-shell">
  <header class="topbar">
    <div class="topbar-left">
      <button type="button" class="brand-link" onclick={onBackHome} aria-label="Voltar para o início">
        skriwo
      </button>
      <span class="divider">/</span>
      <span class="slug-title">{slug}</span>
    </div>

    <div class="topbar-right">
      <span
        class="status-indicator"
        class:saving={status === 'salvando' || status === 'carregando'}
        class:warning={status === 'reconectando' || status === 'conflito' || status === 'erro'}
        aria-live="polite"
      >
        <span class="status-dot"></span>
        <span>{statusLabel}</span>
      </span>
      <ThemeToggle />
    </div>
  </header>

  {#if conflictData}
    <div class="conflict-bar" role="alert">
      <span class="conflict-text">Alguém editou esta nota.</span>
      <div class="conflict-actions">
        <button type="button" class="conflict-btn" onclick={acceptServerVersion}>
          Ver a deles
        </button>
        <button type="button" class="conflict-btn primary" onclick={keepMyVersion}>
          Manter a minha
        </button>
      </div>
    </div>
  {/if}

  <main class="editor-main">
    <textarea
      bind:this={textareaEl}
      bind:value={content}
      oninput={handleInput}
      onkeydown={handleKeyDown}
      placeholder="Comece a escrever…"
      spellcheck="true"
      aria-label="Conteúdo da nota {slug}"
    ></textarea>
  </main>
</div>

<style>
  .editor-shell {
    display: flex;
    flex-direction: column;
    height: 100vh;
    width: 100%;
  }

  .topbar {
    display: flex;
    align-items: center;
    justify-content: space-between;
    height: 44px;
    padding: 0 20px;
    border-bottom: 1px solid var(--line);
    flex-shrink: 0;
    font-family: var(--font-mono);
    font-size: 0.85rem;
  }

  .topbar-left {
    display: flex;
    align-items: center;
    gap: 6px;
    min-width: 0;
  }

  .brand-link {
    background: transparent;
    border: none;
    color: var(--muted);
    font-family: var(--font-ui);
    font-weight: 700;
    font-size: 0.92rem;
    letter-spacing: -0.03em;
    cursor: pointer;
    padding: 2px 0;
    transition: color 0.15s ease;
  }

  .brand-link:hover {
    color: var(--fg);
  }

  .divider {
    color: var(--muted);
    user-select: none;
  }

  .slug-title {
    color: var(--fg);
    font-weight: 600;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .topbar-right {
    display: flex;
    align-items: center;
    gap: 12px;
    flex-shrink: 0;
  }

  .status-indicator {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    color: var(--muted);
    font-size: 0.78rem;
  }

  .status-dot {
    width: 6px;
    height: 6px;
    border-radius: 50%;
    background-color: var(--fg);
    display: inline-block;
  }

  .status-indicator.saving .status-dot {
    background-color: var(--muted);
  }

  .status-indicator.warning {
    color: var(--fg);
    font-weight: 600;
  }

  .status-indicator.warning .status-dot {
    background-color: transparent;
    border: 1.5px solid var(--fg);
  }

  .conflict-bar {
    display: flex;
    align-items: center;
    justify-content: space-between;
    flex-wrap: wrap;
    gap: 12px;
    padding: 8px 20px;
    border-bottom: 1px solid var(--fg);
    font-family: var(--font-mono);
    font-size: 0.8rem;
    flex-shrink: 0;
  }

  .conflict-text {
    font-weight: 600;
  }

  .conflict-actions {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .conflict-btn {
    background: transparent;
    border: 1px solid var(--line);
    color: var(--fg);
    font-family: var(--font-mono);
    font-size: 0.78rem;
    padding: 4px 10px;
    cursor: pointer;
    transition: border-color 0.15s ease, background-color 0.15s ease, color 0.15s ease;
  }

  .conflict-btn:hover {
    border-color: var(--fg);
  }

  .conflict-btn.primary {
    background-color: var(--fg);
    color: var(--bg);
    border-color: var(--fg);
  }

  .editor-main {
    flex: 1;
    display: flex;
    overflow: hidden;
  }

  textarea {
    flex: 1;
    width: 100%;
    height: 100%;
    padding: 24px 20px;
    background: transparent;
    border: none;
    color: var(--fg);
    font-family: var(--font-mono);
    font-size: 1rem;
    line-height: 1.65;
    resize: none;
    outline: none;
  }

  textarea::placeholder {
    color: var(--muted);
    opacity: 0.45;
  }

  @media (min-width: 768px) {
    .topbar,
    .conflict-bar {
      padding-left: 32px;
      padding-right: 32px;
    }

    textarea {
      padding: 32px;
      font-size: 1.05rem;
    }
  }
</style>
