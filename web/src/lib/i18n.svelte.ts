export type Locale = 'pt-BR' | 'en-US' | 'es';

const STORAGE_KEY = 'skriwo-lang';

export interface Translations {
  home: {
    subtitle: string;
    placeholder: string;
    openButtonAria: string;
    previewPrefix: string;
    privacyTerms: string;
    footerNavAria: string;
  };
  theme: {
    lightLabel: string;
    darkLabel: string;
    switchToLightAria: string;
    switchToDarkAria: string;
  };
  validation: {
    empty: string;
    maxDepth: (max: number) => string;
    doubleSlashes: string;
    maxSegmentLength: string;
    reserved: (seg: string) => string;
    invalidChars: string;
    rateLimitedFetch: string;
    loadFailed: string;
    offline: string;
    tooLarge: string;
    rateLimitedSave: (seconds: number) => string;
    saveFailed: string;
  };
  editor: {
    backHomeAria: string;
    breadcrumbAria: string;
    statusLoading: string;
    statusSaving: string;
    statusSaved: string;
    statusReconnecting: string;
    statusConflict: string;
    statusError: string;
    subpagesLabel: string;
    subpagesEmpty: string;
    subpageNewBtn: string;
    subpageInputPlaceholder: string;
    subpageGoBtn: string;
    conflictNotice: string;
    conflictViewTheirs: string;
    conflictKeepMine: string;
    textareaPlaceholder: string;
    textareaAria: (slug: string) => string;
  };
  legal: {
    pageTitle: string;
    backToApp: string;
    heading: string;
    subtitle: string;
    sec1Title: string;
    sec1Body: string;
    sec2Title: string;
    sec2Intro: string;
    sec2Item1Title: string;
    sec2Item1Body: string;
    sec2Item2Title: string;
    sec2Item2Body: string;
    sec2Item3Title: string;
    sec2Item3Body: string;
    sec3Title: string;
    sec3Body1: string;
    sec3Body2Label: string;
    sec3Body2Text: string;
    sec4Title: string;
    sec4Body1: string;
    sec4Body2: string;
    lastUpdated: string;
  };
}

const dictionaries: Record<Locale, Translations> = {
  'pt-BR': {
    home: {
      subtitle: 'sem login, sem configuração. só uma url e uma página em branco.',
      placeholder: 'minha-nota',
      openButtonAria: 'Abrir ou criar nota',
      previewPrefix: 'abrirá como',
      privacyTerms: 'Privacidade & Termos',
      footerNavAria: 'Links institucionais'
    },
    theme: {
      lightLabel: '☀ claro',
      darkLabel: '☾ escuro',
      switchToLightAria: 'Ativar modo claro',
      switchToDarkAria: 'Ativar modo escuro'
    },
    validation: {
      empty: 'Digite um nome para a nota.',
      maxDepth: (max) => `Máximo de ${max} níveis de subpáginas permitidos.`,
      doubleSlashes: 'Caminho inválido (evite barras duplas "//").',
      maxSegmentLength: 'Cada nível deve ter no máximo 64 caracteres.',
      reserved: (seg) => `'${seg}' é um caminho reservado do sistema.`,
      invalidChars: 'Use apenas letras sem acento, números, hífens e "/" para subpáginas.',
      rateLimitedFetch: 'Muitas requisições. Aguarde alguns segundos.',
      loadFailed: 'Não foi possível carregar a nota.',
      offline: 'Sem conexão com o servidor.',
      tooLarge: 'Limite de 200 KB excedido.',
      rateLimitedSave: (s) => `Aguarde ${s}s para salvar`,
      saveFailed: 'Erro ao salvar a nota.'
    },
    editor: {
      backHomeAria: 'Voltar para o início',
      breadcrumbAria: 'Caminho da nota',
      statusLoading: 'Carregando…',
      statusSaving: 'Salvando…',
      statusSaved: 'Salvo',
      statusReconnecting: 'Reconectando…',
      statusConflict: 'Conflito',
      statusError: 'Erro',
      subpagesLabel: 'subpáginas:',
      subpagesEmpty: 'nenhuma criada',
      subpageNewBtn: '+ nova',
      subpageInputPlaceholder: 'nome-da-subpagina',
      subpageGoBtn: 'ir →',
      conflictNotice: 'Alguém editou esta nota.',
      conflictViewTheirs: 'Ver a deles',
      conflictKeepMine: 'Manter a minha',
      textareaPlaceholder: 'Comece a escrever…',
      textareaAria: (slug) => `Conteúdo da nota ${slug}`
    },
    legal: {
      pageTitle: 'Privacidade & Termos | Skriwo',
      backToApp: '← voltar ao skriwo',
      heading: 'Privacidade, Transparência e Termos de Uso',
      subtitle:
        'Em conformidade com a LGPD (Lei nº 13.709/2018), o Marco Civil da Internet (Lei nº 12.965/2014) e o Código de Defesa do Consumidor (Lei nº 8.078/1990).',
      sec1Title: '1. Nosso Princípio: Minimização e Zero Cadastro',
      sec1Body:
        'O Skriwo foi projetado sob o princípio da minimização de dados (Art. 6º, III da LGPD). Não exigimos criação de conta, login, nome, CPF, endereço de e-mail ou telefone para criar ou editar notas. Também não utilizamos cookies publicitários, rastreadores comportamentais de terceiros nem comercializamos informações de usuários.',
      sec2Title: '2. Quais Informações Coletamos e Por Quê',
      sec2Intro:
        'Para manter o serviço rápido, funcional e protegido contra abusos, tratamos estritamente os seguintes dados técnicos:',
      sec2Item1Title: 'Conteúdo e Endereço das Notas (slug, texto, versão e data/hora):',
      sec2Item1Body:
        'Armazenados no banco de dados exclusivamente para entregar a funcionalidade de bloco de notas colaborativo e sincronização em tempo real entre abas e dispositivos (Execução de serviço solicitado pelo usuário — Art. 7º, V da LGPD).',
      sec2Item2Title: 'Endereço IP e Registros Técnicos de Conexão:',
      sec2Item2Body:
        'Processados temporariamente em memória RAM (com descarte automático após 10 minutos de inatividade) para controle de taxa de requisições (Rate Limiting contra spam, robôs e ataques de negação de serviço — Legítimo Interesse e Segurança da Plataforma, Art. 7º, IX da LGPD), além da guarda de registros de acesso a aplicações de internet exigida pelo Art. 15 do Marco Civil da Internet (Lei nº 12.965/2014).',
      sec2Item3Title: 'Preferências Visuais e de Idioma no Navegador (localStorage):',
      sec2Item3Body:
        'Armazenamos apenas as chaves skriwo-theme e skriwo-lang localmente no seu próprio dispositivo para lembrar sua escolha de tema (claro/escuro) e idioma. Esses dados não são enviados ao servidor.',
      sec3Title: '3. Natureza Pública das URLs e Dever de Cuidado',
      sec3Body1:
        'Em atenção ao dever de informação clara (Art. 6º, III do CDC), ressaltamos que qualquer nota criada no Skriwo é acessível por qualquer pessoa que conheça ou digite a mesma URL (por exemplo, skriwo.com/minha-nota).',
      sec3Body2Label: 'Recomendação de segurança:',
      sec3Body2Text:
        'Não utilize endereços óbvios ou previsíveis para guardar senhas, chaves privadas, dados bancários, documentos pessoais sensíveis ou segredos confidenciais. O usuário é integralmente responsável pelo conteúdo que publica nas notas.',
      sec4Title: '4. Direitos do Titular e Canal de Contato',
      sec4Body1:
        'Nos termos do Art. 18 da LGPD, você pode editar, limpar ou sobrescrever o conteúdo de qualquer nota instantaneamente pela própria interface do editor.',
      sec4Body2:
        'O Skriwo é um projeto de código aberto licenciado sob a licença MIT. Para dúvidas sobre privacidade, relato de abuso ou solicitações referentes a dados pessoais, entre em contato através do repositório oficial no GitHub:',
      lastUpdated: 'Última atualização: Novembro de 2026'
    }
  },
  'en-US': {
    home: {
      subtitle: 'no login, no setup. just a url and a blank page.',
      placeholder: 'my-note',
      openButtonAria: 'Open or create note',
      previewPrefix: 'will open as',
      privacyTerms: 'Privacy & Terms',
      footerNavAria: 'Institutional links'
    },
    theme: {
      lightLabel: '☀ light',
      darkLabel: '☾ dark',
      switchToLightAria: 'Switch to light mode',
      switchToDarkAria: 'Switch to dark mode'
    },
    validation: {
      empty: 'Enter a name for the note.',
      maxDepth: (max) => `Maximum of ${max} subpage levels allowed.`,
      doubleSlashes: 'Invalid path (avoid double slashes "//").',
      maxSegmentLength: 'Each level must be at most 64 characters.',
      reserved: (seg) => `'${seg}' is a reserved system path.`,
      invalidChars: 'Use only unaccented letters, numbers, hyphens, and "/" for subpages.',
      rateLimitedFetch: 'Too many requests. Please wait a few seconds.',
      loadFailed: 'Could not load the note.',
      offline: 'No connection to the server.',
      tooLarge: '200 KB size limit exceeded.',
      rateLimitedSave: (s) => `Wait ${s}s before saving`,
      saveFailed: 'Failed to save the note.'
    },
    editor: {
      backHomeAria: 'Back to home',
      breadcrumbAria: 'Note breadcrumb',
      statusLoading: 'Loading…',
      statusSaving: 'Saving…',
      statusSaved: 'Saved',
      statusReconnecting: 'Reconnecting…',
      statusConflict: 'Conflict',
      statusError: 'Error',
      subpagesLabel: 'subpages:',
      subpagesEmpty: 'none created',
      subpageNewBtn: '+ new',
      subpageInputPlaceholder: 'subpage-name',
      subpageGoBtn: 'go →',
      conflictNotice: 'Someone edited this note.',
      conflictViewTheirs: 'View theirs',
      conflictKeepMine: 'Keep mine',
      textareaPlaceholder: 'Start typing…',
      textareaAria: (slug) => `Content of note ${slug}`
    },
    legal: {
      pageTitle: 'Privacy & Terms | Skriwo',
      backToApp: '← back to skriwo',
      heading: 'Privacy, Transparency & Terms of Use',
      subtitle:
        'In compliance with data protection principles (LGPD Law No. 13.709/2018, Brazilian Civil Rights Framework for the Internet Law No. 12.965/2014, and international privacy standards).',
      sec1Title: '1. Our Principle: Data Minimization & Zero Sign-Up',
      sec1Body:
        'Skriwo is built on the principle of data minimization. We do not require account creation, login, name, government ID, email address, or phone number to create or edit notes. We do not use advertising cookies, third-party behavioral trackers, or sell user information.',
      sec2Title: '2. What Information We Collect and Why',
      sec2Intro:
        'To keep the service fast, reliable, and protected against abuse, we strictly process the following technical data:',
      sec2Item1Title: 'Note Content and Path (slug, text, version, and timestamps):',
      sec2Item1Body:
        'Stored in the database exclusively to deliver the collaborative notepad functionality and real-time synchronization across browser tabs and devices.',
      sec2Item2Title: 'IP Address and Technical Connection Logs:',
      sec2Item2Body:
        'Temporarily processed in RAM (automatically discarded after 10 minutes of inactivity) for request Rate Limiting against spam, bots, and Denial-of-Service attacks (Legitimate Interest & Platform Security), as well as mandatory access log retention under Art. 15 of the Brazilian Marco Civil da Internet.',
      sec2Item3Title: 'Visual & Language Preferences in the Browser (localStorage):',
      sec2Item3Body:
        'We store only the skriwo-theme and skriwo-lang keys locally on your own device to remember your light/dark mode and language preferences. This data is never sent to the server.',
      sec3Title: '3. Public Nature of URLs & Duty of Care',
      sec3Body1:
        'Please note that any pad created on Skriwo is accessible to anyone who knows or types the same URL (for example, skriwo.com/my-note).',
      sec3Body2Label: 'Security recommendation:',
      sec3Body2Text:
        'Do not use obvious or predictable URLs to store passwords, private keys, banking details, sensitive personal documents, or confidential secrets. Users are solely responsible for the content they publish.',
      sec4Title: '4. User Rights & Contact Channel',
      sec4Body1:
        'You can edit, clear, or overwrite the content of any note instantaneously directly through the editor interface.',
      sec4Body2:
        'Skriwo is an open-source project licensed under the MIT License. For privacy inquiries, abuse reports, or personal data requests, contact the project maintainer via the official GitHub repository:',
      lastUpdated: 'Last updated: November 2026'
    }
  },
  es: {
    home: {
      subtitle: 'sin login, sin configuración. solo una url y una página en blanco.',
      placeholder: 'mi-nota',
      openButtonAria: 'Abrir o crear nota',
      previewPrefix: 'se abrirá como',
      privacyTerms: 'Privacidad y Términos',
      footerNavAria: 'Enlaces institucionales'
    },
    theme: {
      lightLabel: '☀ claro',
      darkLabel: '☾ oscuro',
      switchToLightAria: 'Activar modo claro',
      switchToDarkAria: 'Activar modo oscuro'
    },
    validation: {
      empty: 'Escribe un nombre para la nota.',
      maxDepth: (max) => `Se permite un máximo de ${max} niveles de subpáginas.`,
      doubleSlashes: 'Ruta inválida (evita barras dobles "//").',
      maxSegmentLength: 'Cada nivel debe tener como máximo 64 caracteres.',
      reserved: (seg) => `'${seg}' es una ruta reservada del sistema.`,
      invalidChars: 'Usa solo letras sin tilde, números, guiones y "/" para subpáginas.',
      rateLimitedFetch: 'Demasiadas solicitudes. Espera unos segundos.',
      loadFailed: 'No se pudo cargar la nota.',
      offline: 'Sin conexión con el servidor.',
      tooLarge: 'Límite de 200 KB excedido.',
      rateLimitedSave: (s) => `Espera ${s}s para guardar`,
      saveFailed: 'Error al guardar la nota.'
    },
    editor: {
      backHomeAria: 'Volver al inicio',
      breadcrumbAria: 'Ruta de la nota',
      statusLoading: 'Cargando…',
      statusSaving: 'Guardando…',
      statusSaved: 'Guardado',
      statusReconnecting: 'Reconectando…',
      statusConflict: 'Conflicto',
      statusError: 'Error',
      subpagesLabel: 'subpáginas:',
      subpagesEmpty: 'ninguna creada',
      subpageNewBtn: '+ nueva',
      subpageInputPlaceholder: 'nombre-de-subpagina',
      subpageGoBtn: 'ir →',
      conflictNotice: 'Alguien editó esta nota.',
      conflictViewTheirs: 'Ver la suya',
      conflictKeepMine: 'Mantener la mía',
      textareaPlaceholder: 'Empieza a escribir…',
      textareaAria: (slug) => `Contenido de la nota ${slug}`
    },
    legal: {
      pageTitle: 'Privacidad y Términos | Skriwo',
      backToApp: '← volver a skriwo',
      heading: 'Privacidad, Transparencia y Términos de Uso',
      subtitle:
        'En conformidad con la LGPD (Ley nº 13.709/2018), el Marco Civil de Internet (Ley nº 12.965/2014) y las normas de protección al consumidor y privacidad.',
      sec1Title: '1. Nuestro Principio: Minimización de Datos y Cero Registro',
      sec1Body:
        'Skriwo fue diseñado bajo el principio de minimización de datos. No exigimos creación de cuenta, inicio de sesión, nombre, documento de identidad, correo electrónico ni teléfono para crear o editar notas. Tampoco utilizamos cookies publicitarias, rastreadores de terceros ni vendemos información de los usuarios.',
      sec2Title: '2. Qué Información Recopilamos y Por Qué',
      sec2Intro:
        'Para mantener el servicio rápido, funcional y protegido contra abusos, tratamos estrictamente los siguientes datos técnicos:',
      sec2Item1Title: 'Contenido y Dirección de las Notas (slug, texto, versión y fecha/hora):',
      sec2Item1Body:
        'Almacenados en la base de datos exclusivamente para ofrecer la funcionalidad de bloc de notas colaborativo y sincronización en tiempo real entre pestañas y dispositivos.',
      sec2Item2Title: 'Dirección IP y Registros Técnicos de Conexión:',
      sec2Item2Body:
        'Procesados temporalmente en memoria RAM (con descarte automático tras 10 minutos de inactividad) para el control de tasa de solicitudes (Rate Limiting contra spam, bots y ataques de denegación de servicio — Interés Legítimo y Seguridad), además del registro técnico de acceso exigido por el Art. 15 del Marco Civil de Internet.',
      sec2Item3Title: 'Preferencias Visuales y de Idioma en el Navegador (localStorage):',
      sec2Item3Body:
        'Guardamos únicamente las claves skriwo-theme y skriwo-lang localmente en tu propio dispositivo para recordar tu elección de modo claro/oscuro e idioma. Estos datos nunca se envían al servidor.',
      sec3Title: '3. Naturaleza Pública de las URLs y Deber de Cuidado',
      sec3Body1:
        'Ten en cuenta que cualquier nota creada en Skriwo es accesible para cualquier persona que conozca o escriba la misma URL (por ejemplo, skriwo.com/mi-nota).',
      sec3Body2Label: 'Recomendación de seguridad:',
      sec3Body2Text:
        'No utilices direcciones obvias o predecibles para guardar contraseñas, claves privadas, datos bancarios, documentos personales sensibles o secretos confidenciales. El usuario es totalmente responsable del contenido que publica.',
      sec4Title: '4. Derechos del Titular y Canal de Contacto',
      sec4Body1:
        'Puedes editar, borrar o sobrescribir el contenido de cualquier nota instantáneamente desde la propia interfaz del editor.',
      sec4Body2:
        'Skriwo es un proyecto de código abierto bajo la licencia MIT. Para consultas sobre privacidad, reportes de abuso o solicitudes sobre datos personales, contacta al responsable a través del repositorio oficial en GitHub:',
      lastUpdated: 'Última actualización: Noviembre de 2026'
    }
  }
};

function detectInitialLocale(): Locale {
  if (typeof window === 'undefined') {
    return 'pt-BR';
  }
  const saved = window.localStorage.getItem(STORAGE_KEY);
  if (saved === 'pt-BR' || saved === 'en-US' || saved === 'es') {
    return saved;
  }
  const navLang = (window.navigator.language || '').toLowerCase();
  if (navLang.startsWith('pt')) {
    return 'pt-BR';
  }
  if (navLang.startsWith('es')) {
    return 'es';
  }
  return 'en-US';
}

function applyLocaleToDom(locale: Locale) {
  if (typeof document !== 'undefined') {
    document.documentElement.lang = locale;
  }
}

class I18nStore {
  locale = $state<Locale>(detectInitialLocale());

  constructor() {
    applyLocaleToDom(this.locale);
  }

  get t(): Translations {
    return dictionaries[this.locale];
  }

  setLocale = (next: Locale) => {
    this.locale = next;
    applyLocaleToDom(next);
    if (typeof window !== 'undefined') {
      window.localStorage.setItem(STORAGE_KEY, next);
    }
  };
}

export const i18n = new I18nStore();
