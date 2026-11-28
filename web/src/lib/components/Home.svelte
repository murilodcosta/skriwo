<script lang="ts">
  import { normalizeSlug, validateSlug } from '../api/client';
  import { i18n } from '../i18n.svelte';
  import LanguageSelector from './LanguageSelector.svelte';
  import ThemeToggle from './ThemeToggle.svelte';

  interface Props {
    onOpenSlug: (slug: string) => void;
    onOpenLegal: () => void;
  }

  let { onOpenSlug, onOpenLegal }: Props = $props();

  let rawInput = $state('');
  let errorMessage = $state('');

  let normalizedPreview = $derived(normalizeSlug(rawInput));

  function handleSubmit(event: SubmitEvent) {
    event.preventDefault();
    const result = validateSlug(rawInput);
    if (!result.valid) {
      errorMessage = result.reason;
      return;
    }
    errorMessage = '';
    onOpenSlug(result.slug);
  }

  function handleInput() {
    if (errorMessage) {
      errorMessage = '';
    }
  }
</script>

<div class="home-shell">
  <header class="home-topbar">
    <LanguageSelector />
    <ThemeToggle />
  </header>

  <main class="home-center">
    <div class="home-box">
      <div class="brand-header">
        <h1 class="brand-title">skriwo</h1>
        <p class="brand-subtitle">{i18n.t.home.subtitle}</p>
      </div>

      <form class="slug-form" onsubmit={handleSubmit} novalidate>
        <label class="slug-field" for="slug-input">
          <span class="domain-prefix">skriwo.com/</span>
          <!-- svelte-ignore a11y_autofocus -->
          <input
            id="slug-input"
            type="text"
            bind:value={rawInput}
            oninput={handleInput}
            placeholder={i18n.t.home.placeholder}
            autocomplete="off"
            autocapitalize="off"
            spellcheck="false"
            autofocus
          />
        </label>
        <button type="submit" class="go-btn" aria-label={i18n.t.home.openButtonAria}>
          →
        </button>
      </form>

      {#if errorMessage}
        <p class="feedback error" role="alert">{errorMessage}</p>
      {:else if normalizedPreview && normalizedPreview !== rawInput.trim()}
        <p class="feedback preview">{i18n.t.home.previewPrefix} <span>/{normalizedPreview}</span></p>
      {/if}
    </div>
  </main>

  <footer class="home-footer">
    <span class="copyright">© 2026 Murilo Dias da Costa</span>
    <nav class="footer-links" aria-label={i18n.t.home.footerNavAria}>
      <button type="button" class="footer-link" onclick={onOpenLegal}>
        {i18n.t.home.privacyTerms}
      </button>
      <span class="sep">·</span>
      <a
        class="footer-link"
        href="https://github.com/murilodcosta/skriwo"
        target="_blank"
        rel="noopener noreferrer"
      >
        GitHub ↗
      </a>
    </nav>
  </footer>
</div>

<style>
  .home-shell {
    min-height: 100vh;
    display: flex;
    flex-direction: column;
  }

  .home-topbar {
    display: flex;
    align-items: center;
    justify-content: flex-end;
    gap: 8px;
    height: 44px;
    padding: 0 20px;
    flex-shrink: 0;
    position: relative;
    z-index: 10;
  }

  .home-center {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 24px;
  }

  .home-box {
    width: 100%;
    max-width: 460px;
    display: flex;
    flex-direction: column;
    gap: 24px;
  }

  .brand-header {
    display: flex;
    flex-direction: column;
    gap: 6px;
  }

  .brand-title {
    font-size: 1.75rem;
    font-weight: 700;
    letter-spacing: -0.04em;
    line-height: 1.1;
  }

  .brand-subtitle {
    font-size: 0.9rem;
    color: var(--muted);
  }

  .slug-form {
    display: flex;
    align-items: stretch;
    border: 1px solid var(--line);
    transition: border-color 0.15s ease;
  }

  .slug-form:focus-within {
    border-color: var(--fg);
  }

  .slug-field {
    flex: 1;
    display: flex;
    align-items: center;
    padding: 0 14px;
    font-family: var(--font-mono);
    font-size: 0.92rem;
    cursor: text;
  }

  .domain-prefix {
    color: var(--muted);
    user-select: none;
    white-space: nowrap;
  }

  input {
    flex: 1;
    width: 100%;
    height: 46px;
    border: none;
    background: transparent;
    color: var(--fg);
    font-family: var(--font-mono);
    font-size: 0.92rem;
    outline: none;
  }

  input::placeholder {
    color: var(--muted);
    opacity: 0.5;
  }

  .go-btn {
    width: 48px;
    border: none;
    border-left: 1px solid var(--line);
    background: transparent;
    color: var(--fg);
    font-family: var(--font-mono);
    font-size: 1.1rem;
    cursor: pointer;
    transition: background-color 0.15s ease, color 0.15s ease;
  }

  .go-btn:hover {
    background-color: var(--fg);
    color: var(--bg);
  }

  .feedback {
    font-size: 0.82rem;
    font-family: var(--font-mono);
    margin-top: -12px;
  }

  .feedback.error {
    color: var(--fg);
    text-decoration: underline;
  }

  .feedback.preview {
    color: var(--muted);
  }

  .feedback.preview span {
    color: var(--fg);
  }

  .home-footer {
    display: flex;
    align-items: center;
    justify-content: space-between;
    flex-wrap: wrap;
    gap: 12px;
    padding: 14px 20px;
    border-top: 1px solid var(--line);
    font-family: var(--font-mono);
    font-size: 0.76rem;
    color: var(--muted);
    flex-shrink: 0;
  }

  .footer-links {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .footer-link {
    background: transparent;
    border: none;
    color: var(--muted);
    font-family: var(--font-mono);
    font-size: 0.76rem;
    text-decoration: none;
    cursor: pointer;
    padding: 0;
    transition: color 0.15s ease;
  }

  .footer-link:hover {
    color: var(--fg);
    text-decoration: underline;
    text-underline-offset: 3px;
  }

  .sep {
    user-select: none;
  }

  @media (min-width: 768px) {
    .home-topbar,
    .home-footer {
      padding-left: 32px;
      padding-right: 32px;
    }
  }
</style>
