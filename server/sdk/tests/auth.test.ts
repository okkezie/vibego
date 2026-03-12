import { describe, it, expect } from 'vitest';
import { HttpClient } from '../src/http';
import { AuthApi } from '../src/auth';
import { createMockFetch } from './mock-fetch';

function createAuthApi(mockFetch: typeof fetch) {
  const http = new HttpClient({ baseUrl: 'http://localhost:8080', fetch: mockFetch });
  return { auth: new AuthApi(http), http };
}

describe('AuthApi', () => {
  describe('register', () => {
    it('calls POST /api/auth/register with payload', async () => {
      const user = { id: 1, username: 'john', email: 'john@ex.com', role: 'USER', createdAt: '2024-01-01' };
      const mockFetch = createMockFetch(user);
      const { auth } = createAuthApi(mockFetch);

      const result = await auth.register({ username: 'john', password: 'pass', email: 'john@ex.com', role: 'USER' });

      expect(result.username).toBe('john');
      expect(result.email).toBe('john@ex.com');
      expect(mockFetch).toHaveBeenCalledTimes(1);
      const [url, opts] = (mockFetch as any).mock.calls[0];
      expect(url).toContain('/api/auth/register');
      expect(opts.method).toBe('POST');
      expect(JSON.parse(opts.body)).toEqual({
        username: 'john', password: 'pass', email: 'john@ex.com', role: 'USER',
      });
    });

    it('does not auto-store a token on register', async () => {
      const mockFetch = createMockFetch({ id: 1, username: 'jane' });
      const { auth, http } = createAuthApi(mockFetch);
      await auth.register({ username: 'jane', password: 'p', email: 'j@e.com' });
      expect(http.getToken()).toBeUndefined();
    });
  });

  describe('login', () => {
    it('calls POST /api/auth/login and auto-stores the token', async () => {
      const mockFetch = createMockFetch({ token: 'jwt-abc-123', username: 'john', role: 'USER' });
      const { auth, http } = createAuthApi(mockFetch);

      const result = await auth.login({ username: 'john', password: 'pass' });

      expect(result.token).toBe('jwt-abc-123');
      expect(result.username).toBe('john');
      expect(http.getToken()).toBe('jwt-abc-123');

      const [url, opts] = (mockFetch as any).mock.calls[0];
      expect(url).toContain('/api/auth/login');
      expect(opts.method).toBe('POST');
    });

    it('subsequent requests include the auto-stored token', async () => {
      const mockFetch = createMockFetch({ token: 'tok-999', username: 'u' });
      const { auth, http } = createAuthApi(mockFetch);
      await auth.login({ username: 'u', password: 'p' });

      // Now make another call through the same http client
      await http.get('/api/test');
      const secondCall = (mockFetch as any).mock.calls[1];
      expect(secondCall[1].headers['Authorization']).toBe('Bearer tok-999');
    });
  });

  describe('logout', () => {
    it('clears the stored token', async () => {
      const mockFetch = createMockFetch({ token: 'tok', username: 'u' });
      const { auth, http } = createAuthApi(mockFetch);
      await auth.login({ username: 'u', password: 'p' });
      expect(http.getToken()).toBe('tok');

      auth.logout();
      expect(http.getToken()).toBeUndefined();
    });
  });

  describe('setToken / getToken', () => {
    it('manually sets and retrieves a token', () => {
      const { auth } = createAuthApi(createMockFetch({}));
      auth.setToken('manual-token');
      expect(auth.getToken()).toBe('manual-token');
    });
  });

  describe('isAuthenticated', () => {
    it('returns false when no token', () => {
      const { auth } = createAuthApi(createMockFetch({}));
      expect(auth.isAuthenticated()).toBe(false);
    });

    it('returns true after login', async () => {
      const mockFetch = createMockFetch({ token: 'tok', username: 'u' });
      const { auth } = createAuthApi(mockFetch);
      await auth.login({ username: 'u', password: 'p' });
      expect(auth.isAuthenticated()).toBe(true);
    });

    it('returns false after logout', async () => {
      const mockFetch = createMockFetch({ token: 'tok', username: 'u' });
      const { auth } = createAuthApi(mockFetch);
      await auth.login({ username: 'u', password: 'p' });
      auth.logout();
      expect(auth.isAuthenticated()).toBe(false);
    });
  });
});