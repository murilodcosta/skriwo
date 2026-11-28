export type ThemeMode = 'light' | 'dark';

const STORAGE_KEY = 'skriwo-theme';

function detectInitialTheme(): ThemeMode {
  if (typeof window === 'undefined') {
    return 'light';
  }
  const saved = window.localStorage.getItem(STORAGE_KEY);
  if (saved === 'light' || saved === 'dark') {
    return saved;
  }
  return window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light';
}

function applyThemeToDom(mode: ThemeMode) {
  if (typeof document !== 'undefined') {
    document.documentElement.setAttribute('data-theme', mode);
  }
}

class ThemeStore {
  mode = $state<ThemeMode>(detectInitialTheme());

  constructor() {
    applyThemeToDom(this.mode);
  }

  toggle = () => {
    this.mode = this.mode === 'dark' ? 'light' : 'dark';
    applyThemeToDom(this.mode);
    if (typeof window !== 'undefined') {
      window.localStorage.setItem(STORAGE_KEY, this.mode);
    }
  };
}

export const theme = new ThemeStore();
