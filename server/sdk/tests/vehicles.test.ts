import { describe, it, expect } from 'vitest';
import { HttpClient } from '../src/http';
import { VehiclesApi } from '../src/vehicles';
import { createMockFetch } from './mock-fetch';

function createVehiclesApi(mockFetch: typeof fetch) {
  const http = new HttpClient({ baseUrl: 'http://localhost:8080', fetch: mockFetch });
  return new VehiclesApi(http);
}

const SAMPLE_VEHICLE = {
  id: 1,
  name: 'Delivery Van #1',
  capacity: 500,
  make: 'Ford',
  model: 'Transit',
  year: 2022,
  condition: 'Good',
  type: 'VAN',
  status: 'AVAILABLE',
  createdAt: '2024-01-01T00:00:00',
  updatedAt: '2024-01-01T00:00:00',
};

describe('VehiclesApi', () => {
  describe('create', () => {
    it('calls POST /api/vehicles with the payload', async () => {
      const mockFetch = createMockFetch(SAMPLE_VEHICLE);
      const api = createVehiclesApi(mockFetch);

      const result = await api.create({
        name: 'Delivery Van #1',
        capacity: 500,
        type: 'VAN',
      });

      expect(result.id).toBe(1);
      expect(result.name).toBe('Delivery Van #1');
      expect(result.capacity).toBe(500);

      const [url, opts] = (mockFetch as any).mock.calls[0];
      expect(url).toContain('/api/vehicles');
      expect(opts.method).toBe('POST');
      const body = JSON.parse(opts.body);
      expect(body.name).toBe('Delivery Van #1');
      expect(body.capacity).toBe(500);
    });

    it('includes optional fields when provided', async () => {
      const mockFetch = createMockFetch(SAMPLE_VEHICLE);
      const api = createVehiclesApi(mockFetch);

      await api.create({
        name: 'Van',
        capacity: 500,
        make: 'Ford',
        model: 'Transit',
        year: 2022,
        condition: 'Good',
        type: 'VAN',
      });

      const body = JSON.parse((mockFetch as any).mock.calls[0][1].body);
      expect(body.make).toBe('Ford');
      expect(body.model).toBe('Transit');
      expect(body.year).toBe(2022);
      expect(body.condition).toBe('Good');
    });
  });

  describe('get', () => {
    it('calls GET /api/vehicles/{id}', async () => {
      const mockFetch = createMockFetch(SAMPLE_VEHICLE);
      const api = createVehiclesApi(mockFetch);

      const result = await api.get(1);

      expect(result.id).toBe(1);
      expect(result.name).toBe('Delivery Van #1');
      expect(result.status).toBe('AVAILABLE');
      const url = (mockFetch as any).mock.calls[0][0];
      expect(url).toContain('/api/vehicles/1');
    });
  });

  describe('list', () => {
    it('calls GET /api/vehicles', async () => {
      const mockFetch = createMockFetch([SAMPLE_VEHICLE, { ...SAMPLE_VEHICLE, id: 2, name: 'Truck #1' }]);
      const api = createVehiclesApi(mockFetch);

      const result = await api.list();

      expect(result).toHaveLength(2);
      expect(result[0].name).toBe('Delivery Van #1');
      expect(result[1].name).toBe('Truck #1');
      const url = (mockFetch as any).mock.calls[0][0];
      expect(url).toContain('/api/vehicles');
    });

    it('returns empty array when no vehicles', async () => {
      const mockFetch = createMockFetch([]);
      const api = createVehiclesApi(mockFetch);
      const result = await api.list();
      expect(result).toEqual([]);
    });
  });
});