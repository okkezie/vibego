import type { ApiResponse, VibeGoConfig, VibeGoErrorDetail } from './types';

/**
 * Custom error class thrown on non-2xx API responses.
 */
export class VibeGoError extends Error {
  public readonly status: number;
  public readonly statusText: string;
  public readonly url: string;
  public readonly body: unknown;
  public readonly friendlyMessage: string;

  constructor(detail: VibeGoErrorDetail) {
    super(`VibeGo API error ${detail.status} (${detail.statusText}) — ${detail.url}`);
    this.name = 'VibeGoError';
    this.status = detail.status;
    this.statusText = detail.statusText;
    this.url = detail.url;
    this.body = detail.body;
    this.friendlyMessage = extractFriendlyMessage(detail.body) ?? 'Something went wrong. Please try again.';
  }
}

function extractFriendlyMessage(body: unknown): string | null {
  if (!body || typeof body !== 'object') return null;
  const record = body as Record<string, unknown>;
  if (typeof record.message === 'string') {
    return record.message;
  }
  if (record.errors && typeof record.errors === 'object') {
    const errors = record.errors as Record<string, unknown>;
    const firstError = Object.values(errors).find((value) => typeof value === 'string');
    if (typeof firstError === 'string') {
      return firstError;
    }
  }
  return null;
}

/**
 * Low-level HTTP client used internally by every SDK module.
 *
 * - Automatically attaches the JWT Bearer token when available.
 * - Strips Spring HATEOAS `_links` from responses so consumers get clean DTOs.
 * - Uses the native `fetch` API (works in browsers, Node 18+, Deno, Bun).
 */
export class HttpClient {
  private baseUrl: string;
  private token: string | undefined;
  private readonly fetchFn: typeof fetch;

  constructor(config: VibeGoConfig) {
    // Remove trailing slash for consistent URL building
    this.baseUrl = config.baseUrl.replace(/\/+$/, '');
    this.token = config.token;
    this.fetchFn = config.fetch ?? globalThis.fetch.bind(globalThis);
  }

  /** Update the JWT token (e.g. after login). */
  setToken(token: string | undefined): void {
    this.token = token;
  }

  /** Get the current JWT token. */
  getToken(): string | undefined {
    return this.token;
  }

  /** Get the base URL of the API. */
  getBaseUrl(): string {
    return this.baseUrl;
  }

  // ── HTTP verbs ──────────────────────────────────────────────────────────

  async get<T>(path: string, params?: Record<string, string>): Promise<T> {
    const url = this.buildUrl(path, params);
    return this.request<T>(url, { method: 'GET' });
  }

  async post<T>(path: string, body?: unknown): Promise<T> {
    const url = this.buildUrl(path);
    return this.request<T>(url, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: body !== undefined ? JSON.stringify(body) : undefined,
    });
  }

  async patch<T>(path: string, body?: unknown, params?: Record<string, string>): Promise<T> {
    const url = this.buildUrl(path, params);
    return this.request<T>(url, {
      method: 'PATCH',
      headers: { 'Content-Type': 'application/json' },
      body: body !== undefined ? JSON.stringify(body) : undefined,
    });
  }

  async put<T>(path: string, body?: unknown): Promise<T> {
    const url = this.buildUrl(path);
    return this.request<T>(url, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: body !== undefined ? JSON.stringify(body) : undefined,
    });
  }

  async delete<T>(path: string): Promise<T> {
    const url = this.buildUrl(path);
    return this.request<T>(url, { method: 'DELETE' });
  }

  // ── Internals ───────────────────────────────────────────────────────────

  private buildUrl(path: string, params?: Record<string, string>): string {
    const url = new URL(`${this.baseUrl}${path}`);
    if (params) {
      for (const [key, value] of Object.entries(params)) {
        url.searchParams.set(key, value);
      }
    }
    return url.toString();
  }

  private async request<T>(url: string, init: RequestInit): Promise<T> {
    const headers: Record<string, string> = {
      ...(init.headers as Record<string, string> | undefined),
    };

    if (this.token) {
      headers['Authorization'] = `Bearer ${this.token}`;
    }

    const response = await this.fetchFn(url, { ...init, headers });

    if (!response.ok) {
      let body: unknown;
      try {
        body = await response.json();
      } catch {
        body = await response.text().catch(() => null);
      }
      throw new VibeGoError({
        status: response.status,
        statusText: response.statusText,
        url,
        body,
      });
    }

    // 204 No Content
    if (response.status === 204) {
      return undefined as T;
    }

    const json = await response.json();
    return this.unwrapResponse<T>(json);
  }

  private unwrapResponse<T>(data: unknown): T {
    if (data && typeof data === 'object' && 'success' in (data as Record<string, unknown>)) {
      const apiResponse = data as ApiResponse<T>;
      if (!apiResponse.success) {
        throw new VibeGoError({
          status: 400,
          statusText: 'Bad Request',
          url: 'api-response',
          body: apiResponse,
        });
      }
      return this.unwrapHateoas<T>(apiResponse.data);
    }
    return this.unwrapHateoas<T>(data);
  }

  /**
   * Strip Spring HATEOAS `_links` from a single entity or an array of entities
   * so SDK consumers receive clean domain objects.
   */
  private unwrapHateoas<T>(data: unknown): T {
    if (Array.isArray(data)) {
      return data.map((item) => this.stripLinks(item)) as T;
    }
    return this.stripLinks(data) as T;
  }

  private stripLinks(obj: unknown): unknown {
    if (obj === null || obj === undefined || typeof obj !== 'object') {
      return obj;
    }
    const record = obj as Record<string, unknown>;
    const { _links, links, ...rest } = record;
    return rest;
  }
}