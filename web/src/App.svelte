<script lang="ts">
  import { onMount } from 'svelte';
  import Home from './lib/components/Home.svelte';
  import Editor from './lib/components/Editor.svelte';
  import LegalModal from './lib/components/LegalModal.svelte';
  import { validateSlug } from './lib/api/client';
  import { i18n } from './lib/i18n.svelte';

  type RouteView =
    | { kind: 'home' }
    | { kind: 'legal' }
    | { kind: 'pad'; slug: string };

  let currentView = $state<RouteView>(resolveRoute(window.location.pathname));

  function resolveRoute(pathname: string): RouteView {
    const raw = pathname.replace(/^\/+|\/+$/g, '');
    if (!raw) {
      return { kind: 'home' };
    }
    if (raw.toLowerCase() === 'legal' || raw.toLowerCase() === 'privacy') {
      return { kind: 'legal' };
    }
    const check = validateSlug(raw);
    return { kind: 'pad', slug: check.valid ? check.slug : raw };
  }

  function updateDocumentTitle(view: RouteView) {
    if (view.kind === 'home') {
      document.title = 'Skriwo';
    } else if (view.kind === 'legal') {
      document.title = i18n.t.legal.pageTitle;
    } else {
      document.title = `${view.slug} | Skriwo`;
    }
  }

  function navigateToSlug(slug: string) {
    const targetPath = slug ? `/${slug}` : '/';
    if (window.location.pathname !== targetPath) {
      window.history.pushState({}, '', targetPath);
    }
    currentView = slug ? { kind: 'pad', slug } : { kind: 'home' };
    updateDocumentTitle(currentView);
  }

  function navigateToLegal() {
    if (window.location.pathname !== '/legal') {
      window.history.pushState({}, '', '/legal');
    }
    currentView = { kind: 'legal' };
    updateDocumentTitle(currentView);
  }

  onMount(() => {
    if (currentView.kind === 'pad' && window.location.pathname !== `/${currentView.slug}`) {
      window.history.replaceState({}, '', `/${currentView.slug}`);
    }
    updateDocumentTitle(currentView);

    const handlePopState = () => {
      currentView = resolveRoute(window.location.pathname);
      updateDocumentTitle(currentView);
    };

    window.addEventListener('popstate', handlePopState);
    return () => window.removeEventListener('popstate', handlePopState);
  });
</script>

{#if currentView.kind === 'home'}
  <Home onOpenSlug={navigateToSlug} onOpenLegal={navigateToLegal} />
{:else if currentView.kind === 'legal'}
  <LegalModal onClose={() => navigateToSlug('')} />
{:else}
  <Editor
    slug={currentView.slug}
    onBackHome={() => navigateToSlug('')}
    onNavigateSlug={navigateToSlug}
  />
{/if}
