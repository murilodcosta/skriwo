import type { components } from './schema';

export type NoteResponse = components['schemas']['NoteResponse'];
export type UpdateNoteRequest = components['schemas']['UpdateNoteRequest'];
export type ProblemDetail = components['schemas']['ProblemDetail'];
export type PadUpdateEvent = components['schemas']['PadUpdateEvent'];

export const CLIENT_ID: string =
  typeof crypto !== 'undefined' && typeof crypto.randomUUID === 'function'
    ? crypto.randomUUID()
    : 'client-' + Math.random().toString(36).substring(2, 10);

const SLUG_REGEX = /^[a-z0-9](?:[a-z0-9-]{0,62}[a-z0-9])?$/;
const RESERVED_SLUGS = new Set([
  'api',
  'actuator',
  'assets',
  'r',
  'admin',
  'static',
  'health'
]);

/**
 * Normalizes a raw user input into a URL-friendly slug, matching backend SlugValidator.
 */
export function normalizeSlug(raw: string): string {
  return raw
    .trim()
    .toLowerCase()
    .replace(/[\s_]+/g, '-')
    .replace(/-+/g, '-')
    .replace(/^-|-$/g, '');
}

/**
 * Validates whether a normalized slug conforms to backend rules.
 */
export function validateSlug(raw: string): { valid: true; slug: string } | { valid: false; reason: string } {
  const slug = normalizeSlug(raw);
  if (!slug) {
    return { valid: false, reason: 'Digite um nome para a nota.' };
  }
  if (slug.length > 64) {
    return { valid: false, reason: 'O nome deve ter no máximo 64 caracteres.' };
  }
  if (RESERVED_SLUGS.has(slug)) {
    return { valid: false, reason: `'${slug}' é um caminho reservado do sistema.` };
  }
  if (!SLUG_REGEX.test(slug)) {
    return { valid: false, reason: 'Use apenas letras sem acento, números e hífens.' };
  }
  return { valid: true, slug };
}

export type FetchPadResult =
  | { status: 'ok'; pad: NoteResponse }
  | { status: 'not_found' }
  | { status: 'invalid_slug'; detail: string }
  | { status: 'rate_limited'; retryAfter: number; detail: string }
  | { status: 'error'; detail: string };

export async function fetchPad(slug: string): Promise<FetchPadResult> {
  try {
    const response = await fetch(`/api/pads/${encodeURIComponent(slug)}`);
    if (response.ok) {
      const pad = (await response.json()) as NoteResponse;
      return { status: 'ok', pad };
    }
    if (response.status === 404) {
      return { status: 'not_found' };
    }
    const problem = (await response.json().catch(() => ({}))) as ProblemDetail;
    if (response.status === 400) {
      return { status: 'invalid_slug', detail: problem.detail || 'Nome de nota inválido.' };
    }
    if (response.status === 429) {
      const retryHeader = Number(response.headers.get('Retry-After')) || problem.retryAfterSeconds || 5;
      return {
        status: 'rate_limited',
        retryAfter: retryHeader,
        detail: problem.detail || 'Muitas requisições. Aguarde alguns segundos.'
      };
    }
    return { status: 'error', detail: problem.detail || 'Não foi possível carregar a nota.' };
  } catch {
    return { status: 'error', detail: 'Sem conexão com o servidor.' };
  }
}

export type SavePadResult =
  | { status: 'ok'; pad: NoteResponse }
  | { status: 'conflict'; currentVersion: number; currentContent: string }
  | { status: 'too_large'; detail: string }
  | { status: 'rate_limited'; retryAfter: number; detail: string }
  | { status: 'invalid_slug'; detail: string }
  | { status: 'error'; detail: string };

export async function savePad(
  slug: string,
  content: string,
  version: number | null
): Promise<SavePadResult> {
  try {
    const payload: UpdateNoteRequest = {
      content,
      version,
      clientId: CLIENT_ID
    };

    const response = await fetch(`/api/pads/${encodeURIComponent(slug)}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    });

    if (response.ok) {
      const pad = (await response.json()) as NoteResponse;
      return { status: 'ok', pad };
    }

    const problem = (await response.json().catch(() => ({}))) as ProblemDetail;

    if (response.status === 409) {
      return {
        status: 'conflict',
        currentVersion: typeof problem.currentVersion === 'number' ? problem.currentVersion : 0,
        currentContent: typeof problem.currentContent === 'string' ? problem.currentContent : ''
      };
    }
    if (response.status === 413) {
      return { status: 'too_large', detail: problem.detail || 'Limite de 200 KB excedido.' };
    }
    if (response.status === 429) {
      const retryHeader = Number(response.headers.get('Retry-After')) || problem.retryAfterSeconds || 5;
      return {
        status: 'rate_limited',
        retryAfter: retryHeader,
        detail: problem.detail || 'Limite de salvamentos atingido. Aguarde alguns segundos.'
      };
    }
    if (response.status === 400) {
      return { status: 'invalid_slug', detail: problem.detail || 'Nome de nota inválido.' };
    }
    return { status: 'error', detail: problem.detail || 'Erro ao salvar a nota.' };
  } catch {
    return { status: 'error', detail: 'Sem conexão com o servidor.' };
  }
}
