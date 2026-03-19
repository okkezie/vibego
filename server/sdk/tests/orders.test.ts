import { describe, it, expect } from 'vitest';
import { HttpClient } from '../src/http';
import { OrdersApi } from '../src/orders';
import { createMockFetch } from './mock-fetch';

function createOrdersApi(mockFetch: typeof fetch) {
  const http = new HttpClient({ baseUrl: 'http://localhost:8080', fetch: mockFetch });
  return new OrdersApi(http);
}

const SAMPLE_ORDER = {
  id: 10,
  requestId: 1,
  vehicleId: 5,
  driverId: 3,
  status: 'PENDING',
  createdAt: '2024-01-01T00:00:00',
  updatedAt: '2024-01-01T00:00:00',
};

describe('OrdersApi', () => {
  describe('create', () => {
    it('calls POST /api/orders with the payload', async () => {
      const mockFetch = createMockFetch(SAMPLE_ORDER);
      const api = createOrdersApi(mockFetch);

      const result = await api.create({ requestId: 1, vehicleId: 5, driverId: 3 });

      expect(result.id).toBe(10);
      expect(result.requestId).toBe(1);
      expect(result.status).toBe('PENDING');

      const [url, opts] = (mockFetch as any).mock.calls[0];
      expect(url).toContain('/api/orders');
      expect(opts.method).toBe('POST');
      const body = JSON.parse(opts.body);
      expect(body.requestId).toBe(1);
      expect(body.vehicleId).toBe(5);
      expect(body.driverId).toBe(3);
    });
  });

  describe('get', () => {
    it('calls GET /api/orders/{id}', async () => {
      const mockFetch = createMockFetch(SAMPLE_ORDER);
      const api = createOrdersApi(mockFetch);

      const result = await api.get(10);

      expect(result.id).toBe(10);
      expect(result.driverId).toBe(3);
      const url = (mockFetch as any).mock.calls[0][0];
      expect(url).toContain('/api/orders/10');
    });
  });

  describe('cancel', () => {
    it('calls POST /api/orders/{id}/cancel', async () => {
      const cancelled = { ...SAMPLE_ORDER, status: 'CANCELLED' };
      const mockFetch = createMockFetch(cancelled);
      const api = createOrdersApi(mockFetch);

      const result = await api.cancel(10);

      expect(result.status).toBe('CANCELLED');
      const [url, opts] = (mockFetch as any).mock.calls[0];
      expect(url).toContain('/api/orders/10/cancel');
      expect(opts.method).toBe('POST');
    });
  });

  describe('getByDriver', () => {
    it('calls GET /api/orders/driver/{driverId}', async () => {
      const mockFetch = createMockFetch([SAMPLE_ORDER, { ...SAMPLE_ORDER, id: 11 }]);
      const api = createOrdersApi(mockFetch);

      const result = await api.getByDriver(3);

      expect(result).toHaveLength(2);
      expect(result[0].id).toBe(10);
      expect(result[1].id).toBe(11);
      const url = (mockFetch as any).mock.calls[0][0];
      expect(url).toContain('/api/orders/driver/3');
    });

    it('returns empty array when driver has no orders', async () => {
      const mockFetch = createMockFetch([]);
      const api = createOrdersApi(mockFetch);
      const result = await api.getByDriver(99);
      expect(result).toEqual([]);
    });
  });
});