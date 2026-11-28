<script lang="ts">
  import { tick } from 'svelte';
  import { fetchPad, MAX_SLUG_DEPTH, savePad, validateSlug } from '../api/client';
  import { subscribeToPadStream } from '../api/sse';
  import { i18n } from '../i18n.svelte';
  import LanguageSelector from './LanguageSelector.svelte';
  import ThemeToggle from './ThemeToggle.svelte';

  interface Props {
    slug: string;
    onBackHome: () => void;
    onNavigateSlug: (targetSlug: string) => void;
  }

  let { slug, onBackHome, onNavigateSlug }: Props = $props();

  type SyncStatus = 'carregando' | 'salvo' | 'salvando' | 'reconectando' | 'conflito' | 'erro';

  const MAX_CHARS = 200_000;
  const DEBOUNCE_MS = 500;

  let content = $state('');
  let version = $state<number | null>(null);
  let subpages = $state<string[]>([]);
  let status = $state<SyncStatus>('carregando');
  let errorDetail = $state('');
  let hasPendingLocalChanges = $state(false);
  let conflictData = $state<{ serverVersion: number; serverContent: string } | null>(null);

  let creatingSubpage = $state(false);
  let newSubpageInput = $state('');
  let subpageError = $state('');

  let textareaEl = $state<HTMLTextAreaElement | null>(null);
  let debounceTimer: ReturnType<typeof setTimeout> | null = null;
  let saveInFlight = false;
  let queuedSaveAfterFlight = false;

  let breadcrumbSegments = $derived.by(() => {
    const parts = slug.split('/');
    return parts.map((label, idx) => ({
      label,
      fullPath: parts.slice(0, idx + 1).join('/'),
      isLast: idx === parts.length - 1
    }));
  });

  let canCreateChildSubpage = $derived(slug.split('/').length < MAX_SLUG_DEPTH);

  let statusLabel = $derived.by(() => {
    switch (status) {
      case 'carregando':
        return i18n.t.editor.statusLoading;
      case 'salvando':
        return i18n.t.editor.statusSaving;
      case 'salvo':
        return i18n.t.editor.statusSaved;
      case 'reconectando':
        return i18n.t.editor.statusReconnecting;
      case 'conflito':
        return i18n.t.editor.statusConflict;
      case 'erro':
        return errorDetail || i18n.t.editor.statusError;
    }
  });

  function formatRelativeSubpage(childSlug: string): string {
    const prefix = slug + '/';
    return childSlug.startsWith(prefix) ? '/' + childSlug.slice(prefix.length) : '/' + childSlug;
  }

  function handleSubpageCreateSubmit(event: SubmitEvent) {
    event.preventDefault();
    const cleanedChild = newSubpageInput.trim().replace(/^\/+|\/+$/g, '');
    if (!cleanedChild) {
      creatingSubpage = false;
      return;
    }
    const candidate = `${slug}/${cleanedChild}`;
    const check = validateSlug(candidate);
    if (!check.valid) {
      subpageError = check.reason;
      return;
    }
    subpageError = '';
    newSubpageInput = '';
    creatingSubpage = false;
    onNavigateSlug(check.slug);
  }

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
      errorDetail = i18n.t.validation.tooLarge;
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
        if (result.pad.subpages) {
          subpages = result.pad.subpages;
        }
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
        errorDetail = i18n.t.validation.tooLarge;
      } else if (result.status === 'rate_limited') {
        status = 'erro';
        errorDetail = i18n.t.validation.rateLimitedSave(result.retryAfter);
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
    subpages = [];
    status = 'carregando';
    errorDetail = '';
    hasPendingLocalChanges = false;
    conflictData = null;
    creatingSubpage = false;
    newSubpageInput = '';
    subpageError = '';
    clearDebounce();

    (async () => {
      const result = await fetchPad(activeSlug);
      if (cancelled) return;

      if (result.status === 'ok') {
        content = result.pad.content ?? '';
        version = result.pad.version;
        subpages = result.pad.subpages ?? [];
        status = 'salvo';
      } else if (result.status === 'not_found') {
        content = '';
        version = null;
        subpages = result.subpages;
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
    <nav class="topbar-left" aria-label={i18n.t.editor.breadcrumbAria}>
      <button type="button" class="brand-link" onclick={onBackHome} aria-label={i18n.t.editor.backHomeAria}>
        skriwo
      </button>
      {#each breadcrumbSegments as seg (seg.fullPath)}
        <span class="divider">/</span>
        {#if seg.isLast}
          <span class="slug-title">{seg.label}</span>
        {:else}
          <button
            type="button"
            class="breadcrumb-link"
            onclick={() => onNavigateSlug(seg.fullPath)}
          >
            {seg.label}
          </button>
        {/if}
      {/each}
    </nav>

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
      <LanguageSelector />
      <ThemeToggle />
    </div>
  </header>

  {#if subpages.length > 0 || canCreateChildSubpage}
    <div class="subpages-bar">
      <div class="subpages-list">
        <span class="subpages-label">{i18n.t.editor.subpagesLabel}</span>
        {#if subpages.length === 0}
          <span class="subpages-empty">{i18n.t.editor.subpagesEmpty}</span>
        {:else}
          {#each subpages as childSlug (childSlug)}
            <button
              type="button"
              class="subpage-chip"
              onclick={() => onNavigateSlug(childSlug)}
            >
              {formatRelativeSubpage(childSlug)}
            </button>
          {/each}
        {/if}

        {#if canCreateChildSubpage}
          {#if !creatingSubpage}
            <button
              type="button"
              class="subpage-add-btn"
              onclick={() => {
                creatingSubpage = true;
                subpageError = '';
              }}
            >
              {i18n.t.editor.subpageNewBtn}
            </button>
          {:else}
            <form class="subpage-form" onsubmit={handleSubpageCreateSubmit}>
              <span class="subpage-prefix">/</span>
              <!-- svelte-ignore a11y_autofocus -->
              <input
                type="text"
                class="subpage-input"
                bind:value={newSubpageInput}
                placeholder={i18n.t.editor.subpageInputPlaceholder}
                autofocus
                onkeydown={(e) => {
                  if (e.key === 'Escape') {
                    creatingSubpage = false;
                    subpageError = '';
                  }
                }}
              />
              <button type="submit" class="subpage-confirm-btn">{i18n.t.editor.subpageGoBtn}</button>
              <button
                type="button"
                class="subpage-cancel-btn"
                onclick={() => {
                  creatingSubpage = false;
                  subpageError = '';
                }}
              >
                ×
              </button>
            </form>
          {/if}
        {/if}
      </div>

      {#if subpageError}
        <span class="subpage-error">{subpageError}</span>
      {/if}
    </div>
  {/if}

  {#if conflictData}
    <div class="conflict-bar" role="alert">
      <span class="conflict-text">{i18n.t.editor.conflictNotice}</span>
      <div class="conflict-actions">
        <button type="button" class="conflict-btn" onclick={acceptServerVersion}>
          {i18n.t.editor.conflictViewTheirs}
        </button>
        <button type="button" class="conflict-btn primary" onclick={keepMyVersion}>
          {i18n.t.editor.conflictKeepMine}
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
      placeholder={i18n.t.editor.textareaPlaceholder}
      spellcheck="true"
      aria-label={i18n.t.editor.textareaAria(slug)}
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
    gap: 12px;
  }

  .topbar-left {
    display: flex;
    align-items: center;
    gap: 6px;
    min-width: 0;
    overflow-x: auto;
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
    flex-shrink: 0;
  }

  .brand-link:hover {
    color: var(--fg);
  }

  .breadcrumb-link {
    background: transparent;
    border: none;
    color: var(--muted);
    font-family: var(--font-mono);
    font-size: 0.85rem;
    cursor: pointer;
    padding: 2px 0;
    transition: color 0.15s ease;
    white-space: nowrap;
  }

  .breadcrumb-link:hover {
    color: var(--fg);
    text-decoration: underline;
    text-underline-offset: 3px;
  }

  .divider {
    color: var(--muted);
    user-select: none;
    flex-shrink: 0;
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
    gap: 8px;
    flex-shrink: 0;
  }

  .status-indicator {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    color: var(--muted);
    font-size: 0.78rem;
    margin-right: 4px;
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

  /* Subpages Bar */
  .subpages-bar {
    display: flex;
    align-items: center;
    justify-content: space-between;
    flex-wrap: wrap;
    gap: 8px;
    min-height: 34px;
    padding: 4px 20px;
    border-bottom: 1px solid var(--line);
    font-family: var(--font-mono);
    font-size: 0.76rem;
    flex-shrink: 0;
  }

  .subpages-list {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 6px;
  }

  .subpages-label {
    color: var(--muted);
    user-select: none;
  }

  .subpages-empty {
    color: var(--muted);
    opacity: 0.6;
  }

  .subpage-chip {
    background: transparent;
    border: 1px solid var(--line);
    color: var(--fg);
    font-family: var(--font-mono);
    font-size: 0.75rem;
    padding: 2px 8px;
    cursor: pointer;
    transition: border-color 0.15s ease, background-color 0.15s ease, color 0.15s ease;
  }

  .subpage-chip:hover {
    border-color: var(--fg);
    background-color: var(--fg);
    color: var(--bg);
  }

  .subpage-add-btn {
    background: transparent;
    border: 1px dashed var(--line);
    color: var(--muted);
    font-family: var(--font-mono);
    font-size: 0.74rem;
    padding: 2px 8px;
    cursor: pointer;
    transition: color 0.15s ease, border-color 0.15s ease;
  }

  .subpage-add-btn:hover {
    color: var(--fg);
    border-color: var(--fg);
  }

  .subpage-form {
    display: inline-flex;
    align-items: center;
    border: 1px solid var(--fg);
    padding-left: 6px;
  }

  .subpage-prefix {
    color: var(--muted);
    user-select: none;
  }

  .subpage-input {
    background: transparent;
    border: none;
    color: var(--fg);
    font-family: var(--font-mono);
    font-size: 0.75rem;
    padding: 2px 6px;
    width: 145px;
    outline: none;
  }

  .subpage-confirm-btn,
  .subpage-cancel-btn {
    background: transparent;
    border: none;
    border-left: 1px solid var(--line);
    color: var(--fg);
    font-family: var(--font-mono);
    font-size: 0.74rem;
    padding: 2px 7px;
    cursor: pointer;
  }

  .subpage-confirm-btn:hover {
    background-color: var(--fg);
    color: var(--bg);
  }

  .subpage-cancel-btn {
    color: var(--muted);
  }

  .subpage-cancel-btn:hover {
    color: var(--fg);
  }

  .subpage-error {
    color: var(--fg);
    text-decoration: underline;
    font-size: 0.74rem;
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
    .subpages-bar,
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
