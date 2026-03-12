import { describe, it, expect, vi } from 'vitest';
import { HttpClient, VibeGoError } from '../src/http';
import { createMockFetch, createNoContentFetch } from './mock-fetch';

describe('HttpClient', () => {
  const BASE = 'http://localhost:8080';

  describe('constructor', () => {
    it('strips trailing slashes from baseUrl', async () => {
      const mockFetch = createMockFetch({ ok: true });
      const client = new HttpClient({ baseUrl: 'http://example.com///', fetch: mockFetch });
      await client.get('/test');
      expect(mockFetch).toHaveBeenCalledWith(
        'http://example.com/test',
        expect.any(Object),
      );
    });

    it('uses provided token from config', async () => {
      const mockFetch = createMockFetch({});
      const client = new HttpClient({ baseUrl: BASE, token: 'initial-token', fetch: mockFetch });
      await client.get('/test');
      const callArgs = mockFetch.mock.calls[0];
      expect(callArgs[1].headers['Authorization']).toBe('Bearer initial-token');
    });
  });

  describe('token management', () => {
    it('setToken / getToken work correctly', () => {
      const client = new HttpClient({ baseUrl: BASE, fetch: createMockFetch({}) });
      expect(client.getToken()).toBeUndefined();
      client.setToken('abc');
      expect(client.getToken()).toBe('abc');
      client.setToken(undefined);
      expect(client.getToken()).toBeUndefined();
    });

    it('does not send Authorization header when no token is set', async () => {
      const mockFetch = createMockFetch({});
      const client = new HttpClient({ baseUrl: BASE, fetch: mockFetch });
      await client.get('/test');
      const headers = mockFetch.mock.calls[0][1].headers;
      expect(headers['Authorization']).toBeUndefined();
    });

    it('sends Authorization header when token is set', async () => {
      const mockFetch = createMockFetch({});
      const client = new HttpClient({ baseUrl: BASE, fetch: mockFetch });
      client.setToken('my-jwt');
      await client.get('/test');
      const headers = mockFetch.mock.calls[0][1].headers;
      expect(headers['Authorization']).toBe('Bearer my-jwt');
    });
  });

  describe('HTTP verbs', () => {
    it('GET sends correct method and no body', async () => {
      const mockFetch = createMockFetch({ data: 1 });
      const client = new HttpClient({ baseUrl: BASE, fetch: mockFetch });
      const result = await client.get('/items');
      expect(mockFetch).toHaveBeenCalledWith(
        `${BASE}/items`,
        expect.objectContaining({ method: 'GET' }),
      );
      expect(result).toEqual({ data: 1 });
    });

    it('GET with query params appends them to the URL', async () => {
      const mockFetch = createMockFetch({});
      const client = new HttpClient({ baseUrl: BASE, fetch: mockFetch });
      await client.get('/search', { q: 'hello', page: '2' });
      const calledUrl = mockFetch.mock.calls[0][0];
      expect(calledUrl).toContain('q=hello');
      expect(calledUrl).toContain('page=2');
    });

    it('POST sends JSON body with Content-Type header', async () => {
      const mockFetch = createMockFetch({ id: 1 });
      const client = new HttpClient({ baseUrl: BASE, fetch: mockFetch });
      const body = { name: 'test' };
      await client.post('/items', body);
      const callArgs = mockFetch.mock.calls[0];
      expect(callArgs[1].method).toBe('POST');
      expect(callArgs[1].headers['Content-Type']).toBe('application/json');
      expect(callArgs[1].body).toBe(JSON.stringify(body));
    });

    it('POST without body sends undefined body', async () => {
      const mockFetch = createMockFetch({});
      const client = new HttpClient({ baseUrl: BASE, fetch: mockFetch });
      await client.post('/items');
      expect(mockFetch.mock.calls[0][1].body).toBeUndefined();
    });

    it('PATCH sends correct method with query params', async () => {
      const mockFetch = createMockFetch({ updated: true });
      const client = new HttpClient({ baseUrl: BASE, fetch: mockFetch });
      await client.patch('/items/1', undefined, { status: 'ACTIVE' });
      const callArgs = mockFetch.mock.calls[0];
      expect(callArgs[1].method).toBe('PATCH');
      expect(callArgs[0]).toContain('status=ACTIVE');
    });

    it('PUT sends correct method and body', async () => {
      const mockFetch = createMockFetch({});
      const client = new HttpClient({ baseUrl: BASE, fetch: mockFetch });
      await client.put('/items/1', { name: 'updated' });
      expect(mockFetch.mock.calls[0][1].method).toBe('PUT');
      expect(mockFetch.mock.calls[0][1].body).toBe(JSON.stringify({ name: 'updated' }));
    });

    it('DELETE sends correct method', async () => {
      const mockFetch = createMockFetch({});
      const client = new HttpClient({ baseUrl: BASE, fetch: mockFetch });
      await client.delete('/items/1');
      expect(mockFetch.mock.calls[0][1].method).toBe('DELETE');
    });
  });

  describe('HATEOAS unwrapping', () => {
    it('strips _links from a single entity', async () => {
      const mockFetch = createMockFetch({
        id: 1,
        name: 'Test',
        _links: { self: { href: '/api/items/1' } },
      });
      const client = new HttpClient({ baseUrl: BASE, fetch: mockFetch });
      const result = await client.get<{ id: number; name: string }>('/items/1');
      expect(result).toEqual({ id: 1, name: 'Test' });
      expect((result as any)._links).toBeUndefined();
    });

    it('strips _links from an array of entities', async () => {
      const mockFetch = createMockFetch([
        { id: 1, _links: { self: { href: '/1' } } },
        { id: 2, _links: { self: { href: '/2' } } },
      ]);
      const client = new HttpClient({ baseUrl: BASE, fetch: mockFetch });
      const result = await client.get<{ id: number }[]>('/items');
      expect(result).toEqual([{ id: 1 }, { id: 2 }]);
    });

    it('strips links (without underscore) from entities', async () => {
      const mockFetch = createMockFetch({
        id: 1,
        links: [{ rel: 'self', href: '/1' }],
      });
      const client = new HttpClient({ baseUrl: BASE, fetch: mockFetch });
      const result = await client.get<{ id: number }>('/items/1');
      expect(result).toEqual({ id: 1 });
    });

    it('passes through primitives unchanged', async () => {
      const mockFetch = createMockFetch('hello');
      const client = new HttpClient({ baseUrl: BASE, fetch: mockFetch });
      const result = await client.get<string>('/test');
      expect(result).toBe('hello');
    });

    it('passes through null unchanged', async () => {
      const mockFetch = createMockFetch(null);
      const client = new HttpClient({ baseUrl: BASE, fetch: mockFetch });
      const result = await client.get('/test');
      expect(result).toBeNull();
    });
  });

  describe('error handling', () => {
    it('throws VibeGoError on non-2xx response', async () => {
      const mockFetch = createMockFetch(
        { message: 'Not found' },
        { status: 404, statusText: 'Not Found' },
      );
      const client = new HttpClient({ baseUrl: BASE, fetch: mockFetch });

      await expect(client.get('/missing')).rejects.toThrow(VibeGoError);

      try {
        await client.get('/missing');
      } catch (err) {
        const e = err as VibeGoError;
        expect(e.status).toBe(404);
        expect(e.statusText).toBe('Not Found');
        expect(e.body).toEqual({ message: 'Not found' });
        expect(e.url).toContain('/missing');
        expect(e.name).toBe('VibeGoError');
      }
    });

    it('throws VibeGoError on 401 Unauthorized', async () => {
      const mockFetch = createMockFetch(null, { status: 401, statusText: 'Unauthorized' });
      const client = new HttpClient({ baseUrl: BASE, fetch: mockFetch });
      await expect(client.get('/protected')).rejects.toThrow(VibeGoError);
    });

    it('throws VibeGoError on 500 Internal Server Error', async () => {
      const mockFetch = createMockFetch(
        { error: 'Internal' },
        { status: 500, statusText: 'Internal Server Error' },
      );
      const client = new HttpClient({ baseUrl: BASE, fetch: mockFetch });
      await expect(client.post('/crash')).rejects.toThrow(VibeGoError);
    });
  });

  describe('204 No Content', () => {
    it('returns undefined for 204 responses', async () => {
      const mockFetch = createNoContentFetch();
      const client = new HttpClient({ baseUrl: BASE, fetch: mockFetch });
      const result = await client.delete('/items/1');
      expect(result).toBeUndefined();
    });
  });
});