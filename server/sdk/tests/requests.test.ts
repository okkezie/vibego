import { describe, it, expect } from 'vitest';
import { HttpClient } from '../src/http';
import { RequestsApi } from '../src/requests';
import { RequestStatus } from '../src/types';
import { createMockFetch } from './mock-fetch';

function createRequestsApi(mockFetch: typeof fetch) {
  const http = new HttpClient({ baseUrl: 'http://localhost:8080', fetch: mockFetch });
  return new RequestsApi(http);
}

const SAMPLE_REQUEST = {
  id: 1,
  userId: 'john',
  packageType: 'electronics',
  weight: 2.5,
  fragility: true,
  description: 'Laptop',
  urgency: 'high',
  category: 'fragile',
  pickupLocation: '123 Main St',
  deliveryLocation: '456 Oak Ave',
  orderId: null,
  status: 'PENDING',
  driversNotified: 0,
  driversAccepted: 0,
  driversFound: 0,
  callbackUrl: null,
  notifiedDrivers: [],
  createdAt: '2024-01-01T00:00:00',
  updatedAt: '2024-01-01T00:00:00',
};

describe('RequestsApi', () => {
  describe('create', () => {
    it('calls POST /api/requests with the payload', async () => {
      const mockFetch = createMockFetch(SAMPLE_REQUEST);
      const api = createRequestsApi(mockFetch);

      const payload = {
        userId: 'john',
        packageType: 'electronics',
        weight: 2.5,
        urgency: 'high',
        category: 'fragile',
        pickupLocation: '123 Main St',
        deliveryLocation: '456 Oak Ave',
      };

      const result = await api.create(payload);

      expect(result.id).toBe(1);
      expect(result.status).toBe('PENDING');
      expect(result.packageType).toBe('electronics');

      const [url, opts] = (mockFetch as any).mock.calls[0];
      expect(url).toContain('/api/requests');
      expect(opts.method).toBe('POST');
      expect(JSON.parse(opts.body).userId).toBe('john');
    });

    it('includes optional fields when provided', async () => {
      const mockFetch = createMockFetch(SAMPLE_REQUEST);
      const api = createRequestsApi(mockFetch);

      await api.create({
        userId: 'john',
        packageType: 'electronics',
        weight: 2.5,
        fragility: true,
        description: 'Handle with care',
        urgency: 'high',
        category: 'fragile',
        pickupLocation: 'A',
        deliveryLocation: 'B',
        callbackUrl: 'https://webhook.example.com',
      });

      const body = JSON.parse((mockFetch as any).mock.calls[0][1].body);
      expect(body.fragility).toBe(true);
      expect(body.description).toBe('Handle with care');
      expect(body.callbackUrl).toBe('https://webhook.example.com');
    });
  });

  describe('getStatus', () => {
    it('calls GET /api/requests/{id}/status', async () => {
      const mockFetch = createMockFetch({ ...SAMPLE_REQUEST, status: 'DRIVERS_NOTIFIED' });
      const api = createRequestsApi(mockFetch);

      const result = await api.getStatus(42);

      expect(result.status).toBe('DRIVERS_NOTIFIED');
      const url = (mockFetch as any).mock.calls[0][0];
      expect(url).toContain('/api/requests/42/status');
    });
  });

  describe('updateStatus', () => {
    it('calls PATCH /api/requests/{id}/status with status query param', async () => {
      const mockFetch = createMockFetch({ ...SAMPLE_REQUEST, status: 'IN_TRANSIT' });
      const api = createRequestsApi(mockFetch);

      const result = await api.updateStatus(5, RequestStatus.IN_TRANSIT);

      expect(result.status).toBe('IN_TRANSIT');
      const [url, opts] = (mockFetch as any).mock.calls[0];
      expect(url).toContain('/api/requests/5/status');
      expect(url).toContain('status=IN_TRANSIT');
      expect(opts.method).toBe('PATCH');
    });
  });

  describe('list', () => {
    it('calls GET /api/requests', async () => {
      const mockFetch = createMockFetch([SAMPLE_REQUEST, { ...SAMPLE_REQUEST, id: 2 }]);
      const api = createRequestsApi(mockFetch);

      const result = await api.list();

      expect(result).toHaveLength(2);
      expect(result[0].id).toBe(1);
      expect(result[1].id).toBe(2);
      const url = (mockFetch as any).mock.calls[0][0];
      expect(url).toContain('/api/requests');
    });

    it('returns empty array when no requests exist', async () => {
      const mockFetch = createMockFetch([]);
      const api = createRequestsApi(mockFetch);
      const result = await api.list();
      expect(result).toEqual([]);
    });
  });
});