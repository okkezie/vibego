import { describe, it, expect } from 'vitest';
import { HttpClient } from '../src/http';
import { NotificationsApi } from '../src/notifications';
import { createMockFetch } from './mock-fetch';

function createNotificationsApi(mockFetch: typeof fetch) {
  const http = new HttpClient({ baseUrl: 'http://localhost:8080', fetch: mockFetch });
  return new NotificationsApi(http);
}

const SAMPLE_NOTIFICATION = {
  id: 1,
  driverId: 3,
  requestId: 10,
  message: 'New delivery request available',
  type: 'NEW_REQUEST',
  status: 'PENDING',
  createdAt: '2024-01-01T00:00:00',
  expiresAt: '2024-01-01T01:00:00',
};

describe('NotificationsApi', () => {
  describe('getPending', () => {
    it('calls GET /api/notifications/driver/{driverId}', async () => {
      const mockFetch = createMockFetch([SAMPLE_NOTIFICATION]);
      const api = createNotificationsApi(mockFetch);

      const result = await api.getPending(3);

      expect(result).toHaveLength(1);
      expect(result[0].id).toBe(1);
      expect(result[0].driverId).toBe(3);
      expect(result[0].status).toBe('PENDING');
      expect(result[0].message).toBe('New delivery request available');

      const url = (mockFetch as any).mock.calls[0][0];
      expect(url).toContain('/api/notifications/driver/3');
    });

    it('returns empty array when no pending notifications', async () => {
      const mockFetch = createMockFetch([]);
      const api = createNotificationsApi(mockFetch);
      const result = await api.getPending(99);
      expect(result).toEqual([]);
    });

    it('returns multiple notifications', async () => {
      const mockFetch = createMockFetch([
        SAMPLE_NOTIFICATION,
        { ...SAMPLE_NOTIFICATION, id: 2, requestId: 11 },
        { ...SAMPLE_NOTIFICATION, id: 3, requestId: 12 },
      ]);
      const api = createNotificationsApi(mockFetch);
      const result = await api.getPending(3);
      expect(result).toHaveLength(3);
    });
  });

  describe('respond', () => {
    it('calls POST with accept=true query param for accepting', async () => {
      const accepted = { ...SAMPLE_NOTIFICATION, status: 'ACCEPTED' };
      const mockFetch = createMockFetch(accepted);
      const api = createNotificationsApi(mockFetch);

      const result = await api.respond(1, { accept: true, driverId: 3 });

      expect(result.status).toBe('ACCEPTED');
      const [url, opts] = (mockFetch as any).mock.calls[0];
      expect(url).toContain('/api/notifications/1/respond');
      expect(url).toContain('accept=true');
      expect(url).toContain('driverId=3');
      expect(opts.method).toBe('POST');
    });

    it('calls POST with accept=false query param for declining', async () => {
      const declined = { ...SAMPLE_NOTIFICATION, status: 'DECLINED' };
      const mockFetch = createMockFetch(declined);
      const api = createNotificationsApi(mockFetch);

      const result = await api.respond(1, { accept: false, driverId: 3 });

      expect(result.status).toBe('DECLINED');
      const url = (mockFetch as any).mock.calls[0][0];
      expect(url).toContain('accept=false');
      expect(url).toContain('driverId=3');
    });

    it('includes the correct notification ID in the URL', async () => {
      const mockFetch = createMockFetch({ ...SAMPLE_NOTIFICATION, id: 42, status: 'ACCEPTED' });
      const api = createNotificationsApi(mockFetch);

      await api.respond(42, { accept: true, driverId: 7 });

      const url = (mockFetch as any).mock.calls[0][0];
      expect(url).toContain('/api/notifications/42/respond');
      expect(url).toContain('driverId=7');
    });
  });
});