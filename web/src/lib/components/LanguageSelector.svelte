<script lang="ts">
  import { i18n, type Locale } from '../i18n.svelte';

  const options: { code: Locale; label: string; title: string }[] = [
    { code: 'pt-BR', label: 'PT', title: 'Português (Brasil)' },
    { code: 'en-US', label: 'EN', title: 'English (US)' },
    { code: 'es', label: 'ES', title: 'Español' }
  ];
</script>

<div class="lang-selector" role="group" aria-label="Language / Idioma">
  {#each options as opt (opt.code)}
    <button
      type="button"
      class="lang-btn"
      class:active={i18n.locale === opt.code}
      onclick={() => i18n.setLocale(opt.code)}
      title={opt.title}
      aria-pressed={i18n.locale === opt.code}
    >
      {opt.label}
    </button>
  {/each}
</div>

<style>
  .lang-selector {
    display: inline-flex;
    align-items: center;
    border: 1px solid var(--line);
  }

  .lang-btn {
    background: transparent;
    border: none;
    border-right: 1px solid var(--line);
    color: var(--muted);
    font-family: var(--font-mono);
    font-size: 0.72rem;
    padding: 3px 6px;
    cursor: pointer;
    transition: color 0.15s ease, background-color 0.15s ease;
  }

  .lang-btn:last-child {
    border-right: none;
  }

  .lang-btn:hover {
    color: var(--fg);
  }

  .lang-btn.active {
    background-color: var(--fg);
    color: var(--bg);
    font-weight: 600;
  }
</style>
