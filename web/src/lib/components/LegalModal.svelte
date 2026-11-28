<script lang="ts">
  import { i18n } from '../i18n.svelte';
  import LanguageSelector from './LanguageSelector.svelte';
  import ThemeToggle from './ThemeToggle.svelte';

  interface Props {
    onClose: () => void;
  }

  let { onClose }: Props = $props();
</script>

<div class="legal-shell">
  <header class="legal-topbar">
    <button type="button" class="back-btn" onclick={onClose}>
      {i18n.t.legal.backToApp}
    </button>
    <div class="topbar-controls">
      <LanguageSelector />
      <ThemeToggle />
    </div>
  </header>

  <main class="legal-content">
    <article class="legal-article">
      <header class="article-header">
        <h1>{i18n.t.legal.heading}</h1>
        <p class="subtitle">{i18n.t.legal.subtitle}</p>
      </header>

      <section class="legal-section">
        <h2>{i18n.t.legal.sec1Title}</h2>
        <p>{i18n.t.legal.sec1Body}</p>
      </section>

      <section class="legal-section">
        <h2>{i18n.t.legal.sec2Title}</h2>
        <p>{i18n.t.legal.sec2Intro}</p>
        <ul>
          <li>
            <strong>{i18n.t.legal.sec2Item1Title}</strong>
            {i18n.t.legal.sec2Item1Body}
          </li>
          <li>
            <strong>{i18n.t.legal.sec2Item2Title}</strong>
            {i18n.t.legal.sec2Item2Body}
          </li>
          <li>
            <strong>{i18n.t.legal.sec2Item3Title}</strong>
            {i18n.t.legal.sec2Item3Body}
          </li>
        </ul>
      </section>

      <section class="legal-section">
        <h2>{i18n.t.legal.sec3Title}</h2>
        <p>{i18n.t.legal.sec3Body1}</p>
        <p>
          <strong>{i18n.t.legal.sec3Body2Label}</strong>
          {i18n.t.legal.sec3Body2Text}
        </p>
      </section>

      <section class="legal-section">
        <h2>{i18n.t.legal.sec4Title}</h2>
        <p>{i18n.t.legal.sec4Body1}</p>
        <p>
          {i18n.t.legal.sec4Body2}
          <a href="https://github.com/murilodcosta/skriwo" target="_blank" rel="noopener noreferrer">
            github.com/murilodcosta/skriwo ↗
          </a>
        </p>
      </section>

      <footer class="article-footer">
        <span>© 2026 Murilo Dias da Costa</span>
        <span>{i18n.t.legal.lastUpdated}</span>
      </footer>
    </article>
  </main>
</div>

<style>
  .legal-shell {
    min-height: 100vh;
    display: flex;
    flex-direction: column;
  }

  .legal-topbar {
    display: flex;
    align-items: center;
    justify-content: space-between;
    height: 44px;
    padding: 0 20px;
    border-bottom: 1px solid var(--line);
    font-family: var(--font-mono);
    font-size: 0.82rem;
    flex-shrink: 0;
  }

  .topbar-controls {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .back-btn {
    background: transparent;
    border: none;
    color: var(--muted);
    font-family: var(--font-mono);
    font-size: 0.82rem;
    cursor: pointer;
    padding: 4px 0;
    transition: color 0.15s ease;
  }

  .back-btn:hover {
    color: var(--fg);
  }

  .legal-content {
    flex: 1;
    display: flex;
    justify-content: center;
    padding: 40px 24px 64px;
  }

  .legal-article {
    width: 100%;
    max-width: 680px;
    display: flex;
    flex-direction: column;
    gap: 28px;
    line-height: 1.65;
  }

  .article-header {
    display: flex;
    flex-direction: column;
    gap: 8px;
    padding-bottom: 20px;
    border-bottom: 1px solid var(--line);
  }

  h1 {
    font-size: 1.45rem;
    font-weight: 700;
    letter-spacing: -0.03em;
  }

  .subtitle {
    font-size: 0.85rem;
    color: var(--muted);
    font-family: var(--font-mono);
  }

  .legal-section {
    display: flex;
    flex-direction: column;
    gap: 10px;
  }

  h2 {
    font-size: 1rem;
    font-weight: 700;
    letter-spacing: -0.01em;
  }

  p,
  li {
    font-size: 0.92rem;
    color: var(--fg);
  }

  ul {
    padding-left: 20px;
    display: flex;
    flex-direction: column;
    gap: 10px;
  }

  a {
    color: var(--fg);
    text-decoration: underline;
    text-underline-offset: 3px;
  }

  a:hover {
    color: var(--muted);
  }

  .article-footer {
    display: flex;
    justify-content: space-between;
    flex-wrap: wrap;
    gap: 12px;
    padding-top: 20px;
    border-top: 1px solid var(--line);
    font-family: var(--font-mono);
    font-size: 0.78rem;
    color: var(--muted);
  }

  @media (min-width: 768px) {
    .legal-topbar {
      padding-left: 32px;
      padding-right: 32px;
    }
  }
</style>
