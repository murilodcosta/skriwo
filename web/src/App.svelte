<script lang="ts">
  import { onMount } from 'svelte';
  import Home from './lib/components/Home.svelte';

  let currentSlug = $state(extractSlugFromPath(window.location.pathname));

  function extractSlugFromPath(pathname: string): string {
    const trimmed = pathname.replace(/^\/+|\/+$/g, '');
    return trimmed;
  }

  function navigateTo(slug: string) {
    const targetPath = slug ? `/${slug}` : '/';
    if (window.location.pathname !== targetPath) {
      window.history.pushState({}, '', targetPath);
    }
    currentSlug = slug;
    document.title = slug ? `${slug} — Skriwo` : 'Skriwo';
  }

  onMount(() => {
    document.title = currentSlug ? `${currentSlug} — Skriwo` : 'Skriwo';

    const handlePopState = () => {
      currentSlug = extractSlugFromPath(window.location.pathname);
      document.title = currentSlug ? `${currentSlug} — Skriwo` : 'Skriwo';
    };

    window.addEventListener('popstate', handlePopState);
    return () => window.removeEventListener('popstate', handlePopState);
  });
</script>

{#if !currentSlug}
  <Home onOpenSlug={navigateTo} />
{:else}
  <div style="padding: 24px; font-family: var(--font-mono);">
    <button
      onclick={() => navigateTo('')}
      style="background: transparent; border: none; color: var(--muted); cursor: pointer; font-family: inherit;"
    >
      ← skriwo
    </button>
    <p style="margin-top: 16px;">Nota selecionada: <strong>/{currentSlug}</strong></p>
  </div>
{/if}
