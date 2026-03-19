import { vi } from 'vitest';

/**
 * Creates a mock fetch function that returns the given response.
 * Used across all SDK unit tests to avoid real HTTP calls.
 */
export function createMockFetch(
  responseBody: unknown,
  options: { status?: number; statusText?: string; headers?: Record<string, string> } = {},
) {
  const { status = 200, statusText = 'OK' } = options;
  const ok = status >= 200 && status < 300;

  return vi.fn().mockResolvedValue({
    ok,
    status,
    statusText,
    json: async () => responseBody,
    text: async () => JSON.stringify(responseBody),
    headers: new Map(Object.entries(options.headers ?? {})),
  }) as unknown as typeof fetch;
}

/**
 * Creates a mock fetch that rejects with a network error.
 */
export function createFailingFetch(errorMessage = 'Network error') {
  return vi.fn().mockRejectedValue(new Error(errorMessage)) as unknown as typeof fetch;
}

/**
 * Creates a mock fetch that returns a 204 No Content.
 */
export function createNoContentFetch() {
  return vi.fn().mockResolvedValue({
    ok: true,
    status: 204,
    statusText: 'No Content',
    json: async () => { throw new Error('No body'); },
    text: async () => '',
  }) as unknown as typeof fetch;
}