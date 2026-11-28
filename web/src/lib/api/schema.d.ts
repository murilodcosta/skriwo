/**
 * Generated from Skriwo OpenAPI 3 specification (/v3/api-docs).
 * Run `npm run gen:types` while the backend is running on :8080 to refresh.
 */
export interface paths {
  "/api/pads/{slug}": {
    get: operations["getNoteBySlug"];
    put: operations["upsertNote"];
  };
  "/api/pads/{slug}/stream": {
    get: operations["streamNoteUpdates"];
  };
}

export interface components {
  schemas: {
    /** @description Representation of a pad with its current content, optimistic lock version, and existing subpages */
    NoteResponse: {
      /**
       * @description Normalized URL-friendly pad identifier (supports nested paths up to 5 levels)
       * @example my-note/subpage
       */
      slug: string;
      /**
       * @description Plain text content of the pad
       * @example Shopping list: milk, bread
       */
      content: string | null;
      /**
       * Format: int64
       * @description Current optimistic lock version of the pad
       * @example 0
       */
      version: number;
      /**
       * Format: date-time
       * @description Creation timestamp
       */
      createdAt?: string | null;
      /**
       * Format: date-time
       * @description Last update timestamp
       */
      updatedAt?: string | null;
      /**
       * @description Slugs of existing subpages nested under this pad
       */
      subpages?: string[];
    };
    /** @description Payload for creating or updating a pad */
    UpdateNoteRequest: {
      /**
       * @description Text content of the pad (maximum 200,000 characters)
       * @example Hello Skriwo!
       */
      content?: string | null;
      /**
       * Format: int64
       * @description Expected version for optimistic locking (null when creating a new pad)
       * @example 0
       */
      version?: number | null;
      /**
       * @description Client identifier used for SSE echo suppression
       * @example a1b2c3d4
       */
      clientId?: string | null;
    };
    /** @description RFC 7807 Problem Detail error response */
    ProblemDetail: {
      /** Format: uri */
      type?: string;
      title?: string;
      /** Format: int32 */
      status?: number;
      detail?: string;
      /** Format: uri */
      instance?: string;
      currentVersion?: number;
      currentContent?: string | null;
      retryAfterSeconds?: number;
      subpages?: string[];
      timestamp?: string;
      [key: string]: unknown;
    };
    /** @description SSE event payload for pad-updated */
    PadUpdateEvent: {
      content: string | null;
      version: number;
      clientId?: string | null;
    };
  };
}

export interface operations {
  getNoteBySlug: {
    parameters: {
      path: {
        slug: string;
      };
    };
    responses: {
      200: {
        content: {
          "application/json": components["schemas"]["NoteResponse"];
        };
      };
      400: {
        content: {
          "application/problem+json": components["schemas"]["ProblemDetail"];
        };
      };
      404: {
        content: {
          "application/problem+json": components["schemas"]["ProblemDetail"];
        };
      };
      429: {
        content: {
          "application/problem+json": components["schemas"]["ProblemDetail"];
        };
      };
    };
  };
  upsertNote: {
    parameters: {
      path: {
        slug: string;
      };
    };
    requestBody?: {
      content: {
        "application/json": components["schemas"]["UpdateNoteRequest"];
      };
    };
    responses: {
      200: {
        content: {
          "application/json": components["schemas"]["NoteResponse"];
        };
      };
      400: {
        content: {
          "application/problem+json": components["schemas"]["ProblemDetail"];
        };
      };
      409: {
        content: {
          "application/problem+json": components["schemas"]["ProblemDetail"];
        };
      };
      413: {
        content: {
          "application/problem+json": components["schemas"]["ProblemDetail"];
        };
      };
      429: {
        content: {
          "application/problem+json": components["schemas"]["ProblemDetail"];
        };
      };
    };
  };
  streamNoteUpdates: {
    parameters: {
      path: {
        slug: string;
      };
    };
    responses: {
      200: {
        content: {
          "text/event-stream": string;
        };
      };
    };
  };
}
