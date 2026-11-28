<script lang="ts">
  import { onMount } from 'svelte';
  import Home from './lib/components/Home.svelte';
  import Editor from './lib/components/Editor.svelte';
  import { validateSlug } from './lib/api/client';

  let currentSlug = $state(extractSlugFromPath(window.location.pathname));

  function extractSlugFromPath(pathname: string): string {
    const raw = pathname.replace(/^\/+|\/+$/g, '');
    if (!raw) return '';
    const check = validateSlug(raw);
    return check.valid ? check.slug : raw;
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
    if (currentSlug && window.location.pathname !== `/${currentSlug}`) {
      window.history.replaceState({}, '', `/${currentSlug}`);
    }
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
  <Editor slug={currentSlug} onBackHome={() => navigateTo('')} />
{/if}
