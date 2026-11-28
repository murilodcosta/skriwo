<script lang="ts">
  import { theme } from '../theme.svelte';
</script>

<button
  type="button"
  class="theme-toggle"
  onclick={theme.toggle}
  aria-label={theme.mode === 'dark' ? 'Ativar modo claro' : 'Ativar modo escuro'}
  title={theme.mode === 'dark' ? 'Modo claro' : 'Modo escuro'}
>
  {theme.mode === 'dark' ? '☀ claro' : '☾ escuro'}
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
