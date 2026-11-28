<script lang="ts">
  import { i18n } from '../i18n.svelte';
  import { theme } from '../theme.svelte';
</script>

<button
  type="button"
  class="theme-toggle"
  onclick={theme.toggle}
  aria-label={theme.mode === 'dark' ? i18n.t.theme.switchToLightAria : i18n.t.theme.switchToDarkAria}
  title={theme.mode === 'dark' ? i18n.t.theme.switchToLightAria : i18n.t.theme.switchToDarkAria}
>
  {theme.mode === 'dark' ? i18n.t.theme.lightLabel : i18n.t.theme.darkLabel}
</button>

<style>
  .theme-toggle {
    background: transparent;
    border: 1px solid var(--line);
    color: var(--muted);
    font-family: var(--font-mono);
    font-size: 0.75rem;
    padding: 3px 8px;
    cursor: pointer;
    transition: color 0.15s ease, border-color 0.15s ease;
  }

  .theme-toggle:hover {
    color: var(--fg);
    border-color: var(--fg);
  }
</style>
