import type { components } from './schema';

export type NoteResponse = components['schemas']['NoteResponse'];
export type UpdateNoteRequest = components['schemas']['UpdateNoteRequest'];
export type ProblemDetail = components['schemas']['ProblemDetail'];
export type PadUpdateEvent = components['schemas']['PadUpdateEvent'];

export const CLIENT_ID: string =
  typeof crypto !== 'undefined' && typeof crypto.randomUUID === 'function'
    ? crypto.randomUUID()
    : 'client-' + Math.random().toString(36).substring(2, 10);

export const MAX_SLUG_DEPTH = 5;

const SEGMENT_REGEX = /^[a-z0-9](?:[a-z0-9-]{0,62}[a-z0-9])?$/;
const RESERVED_SLUGS = new Set([
  'api',
  'actuator',
  'assets',
  'r',
  'admin',
  'static',
  'health',
  'stream',
  'legal',
  'privacy'
]);

function normalizeSegment(rawSegment: string): string {
  return rawSegment
    .trim()
    .toLowerCase()
    .replace(/[\s_]+/g, '-')
    .replace(/-+/g, '-')
    .replace(/^-+|-+$/g, '');
}

/**
 * Normalizes a raw user input into a URL-friendly (potentially nested) slug,
 * matching backend SlugValidator.
 */
export function normalizeSlug(raw: string): string {
  const trimmed = raw.trim().replace(/^\/+|\/+$/g, '');
  if (!trimmed) {
    return '';
  }
  return trimmed
    .split('/')
    .map(normalizeSegment)
    .join('/');
}

/**
 * Encodes each segment of a slug while preserving '/' separators for URL paths.
 */
export function encodeSlugPath(slug: string): string {
  return slug
    .split('/')
    .map((segment) => encodeURIComponent(segment))
    .join('/');
}

/**
 * Validates whether a raw slug conforms to backend rules (1-5 levels, 1-64 chars per level).
 */
export function validateSlug(raw: string): { valid: true; slug: string } | { valid: false; reason: string } {
  const trimmed = raw.trim().replace(/^\/+|\/+$/g, '');
  if (!trimmed) {
    return { valid: false, reason: 'Digite um nome para a nota.' };
  }

  const rawSegments = trimmed.split('/');
  if (rawSegments.length > MAX_SLUG_DEPTH) {
    return { valid: false, reason: `Máximo de ${MAX_SLUG_DEPTH} níveis de subpáginas permitidos.` };
  }

  const normalizedSegments: string[] = [];
  for (const rawSeg of rawSegments) {
    const seg = normalizeSegment(rawSeg);
    if (!seg) {
      return { valid: false, reason: 'Caminho inválido (evite barras duplas "//").' };
    }
    if (seg.length > 64) {
      return { valid: false, reason: 'Cada nível deve ter no máximo 64 caracteres.' };
    }
    if (RESERVED_SLUGS.has(seg)) {
      return { valid: false, reason: `'${seg}' é um caminho reservado do sistema.` };
    }
    if (!SEGMENT_REGEX.test(seg)) {
      return { valid: false, reason: 'Use apenas letras sem acento, números, hífens e "/" para subpáginas.' };
    }
    normalizedSegments.push(seg);
  }

  return { valid: true, slug: normalizedSegments.join('/') };
}

export type FetchPadResult =
  | { status: 'ok'; pad: NoteResponse }
  | { status: 'not_found'; subpages: string[] }
  | { status: 'invalid_slug'; detail: string }
  | { status: 'rate_limited'; retryAfter: number; detail: string }
  | { status: 'error'; detail: string };

export async function fetchPad(slug: string): Promise<FetchPadResult> {
  try {
    const response = await fetch(`/api/pads/${encodeSlugPath(slug)}`);
    if (response.ok) {
      const pad = (await response.json()) as NoteResponse;
      return { status: 'ok', pad };
    }
    const problem = (await response.json().catch(() => ({}))) as ProblemDetail;
    if (response.status === 404) {
      const subpages = Array.isArray(problem.subpages) ? problem.subpages : [];
      return { status: 'not_found', subpages };
    }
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

    const response = await fetch(`/api/pads/${encodeSlugPath(slug)}`, {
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
