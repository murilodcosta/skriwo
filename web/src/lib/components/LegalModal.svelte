<script lang="ts">
  import ThemeToggle from './ThemeToggle.svelte';

  interface Props {
    onClose: () => void;
  }

  let { onClose }: Props = $props();
</script>

<div class="legal-shell">
  <header class="legal-topbar">
    <button type="button" class="back-btn" onclick={onClose}>
      ← voltar ao skriwo
    </button>
    <ThemeToggle />
  </header>

  <main class="legal-content">
    <article class="legal-article">
      <header class="article-header">
        <h1>Privacidade, Transparência e Termos de Uso</h1>
        <p class="subtitle">
          Em conformidade com a LGPD (Lei nº 13.709/2018), o Marco Civil da Internet (Lei nº 12.965/2014) e o Código de Defesa do Consumidor (Lei nº 8.078/1990).
        </p>
      </header>

      <section class="legal-section">
        <h2>1. Nosso Princípio: Minimização e Zero Cadastro</h2>
        <p>
          O <strong>Skriwo</strong> foi projetado sob o princípio da <em>minimização de dados</em> (Art. 6º, III da LGPD). Não exigimos criação de conta, login, nome, CPF, endereço de e-mail ou telefone para criar ou editar notas. Também não utilizamos cookies publicitários, rastreadores comportamentais de terceiros nem comercializamos informações de usuários.
        </p>
      </section>

      <section class="legal-section">
        <h2>2. Quais Informações Coletamos e Por Quê</h2>
        <p>Para manter o serviço rápido, funcional e protegido contra abusos, tratamos estritamente os seguintes dados técnicos:</p>
        <ul>
          <li>
            <strong>Conteúdo e Endereço das Notas (<code>slug</code>, texto, versão e carimbos de data/hora):</strong>
            Armazenados no banco de dados exclusivamente para entregar a funcionalidade de bloco de notas colaborativo e sincronização em tempo real entre abas e dispositivos (Execução de serviço solicitado pelo usuário — Art. 7º, V da LGPD).
          </li>
          <li>
            <strong>Endereço IP e Registros Técnicos de Conexão:</strong>
            Processados temporariamente em memória RAM (com descarte automático após 10 minutos de inatividade) para controle de taxa de requisições (<em>Rate Limiting</em> contra spam, robôs e ataques de negação de serviço — Legítimo Interesse e Segurança da Plataforma, Art. 7º, IX da LGPD), além da guarda de registros de acesso a aplicações de internet exigida pelo <strong>Art. 15 do Marco Civil da Internet (Lei nº 12.965/2014)</strong>.
          </li>
          <li>
            <strong>Preferência Visual no Navegador (<code>localStorage</code>):</strong>
            Armazenamos apenas a chave <code>skriwo-theme</code> (<code>light</code> ou <code>dark</code>) localmente no seu próprio dispositivo para lembrar sua escolha entre modo claro e escuro. Esse dado não é enviado ao servidor.
          </li>
        </ul>
      </section>

      <section class="legal-section">
        <h2>3. Natureza Pública das URLs e Dever de Cuidado</h2>
        <p>
          Em atenção ao dever de informação clara (Art. 6º, III do CDC), ressaltamos que <strong>qualquer nota criada no Skriwo é acessível por qualquer pessoa que conheça ou digite a mesma URL</strong> (por exemplo, <code>skriwo.com/minha-nota</code>).
        </p>
        <p>
          <strong>Recomendação de segurança:</strong> Não utilize endereços óbvios ou previsíveis para guardar senhas, chaves privadas, dados bancários, documentos pessoais sensíveis ou segredos confidenciais. O usuário é integralmente responsável pelo conteúdo que publica nas notas.
        </p>
      </section>

      <section class="legal-section">
        <h2>4. Direitos do Titular e Canal de Contato</h2>
        <p>
          Nos termos do Art. 18 da LGPD, você pode editar, limpar ou sobrescrever o conteúdo de qualquer nota instantaneamente pela própria interface do editor.
        </p>
        <p>
          O Skriwo é um projeto de código aberto licenciado sob a licença MIT. Para dúvidas sobre privacidade, relato de abuso ou solicitações referentes a dados pessoais, entre em contato com o responsável pelo projeto através do repositório oficial no GitHub:
          <a href="https://github.com/murilodcosta/skriwo" target="_blank" rel="noopener noreferrer">
            github.com/murilodcosta/skriwo ↗
          </a>
        </p>
      </section>

      <footer class="article-footer">
        <span>© 2026 Murilo Dias da Costa</span>
        <span>Última atualização: Novembro de 2026</span>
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

  code {
    font-family: var(--font-mono);
    font-size: 0.84rem;
    border: 1px solid var(--line);
    padding: 1px 5px;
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
