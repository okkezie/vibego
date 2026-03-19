import { describe, it, expect } from 'vitest';
import { HttpClient } from '../src/http';
import { DriversApi } from '../src/drivers';
import { createMockFetch } from './mock-fetch';

function createDriversApi(mockFetch: typeof fetch) {
  const http = new HttpClient({ baseUrl: 'http://localhost:8080', fetch: mockFetch });
  return new DriversApi(http);
}

const SAMPLE_DRIVER = {
  id: 1,
  name: 'John Doe',
  gender: 'Male',
  dob: '1990-01-01',
  address: '123 Main St',
  addressCity: 'New York',
  addressState: 'NY',
  identityType: 'Passport',
  identityNumber: 'P123456',
  identityVerified: true,
  addressVerified: false,
  educationLevel: null,
  educationVerified: false,
  phone: '1234567890',
  email: 'john@example.com',
  userId: 2,
  status: 'AVAILABLE',
  createdAt: '2024-01-01T00:00:00',
  updatedAt: '2024-01-01T00:00:00',
};

describe('DriversApi', () => {
  describe('create', () => {
    it('calls POST /api/drivers with the payload', async () => {
      const mockFetch = createMockFetch(SAMPLE_DRIVER);
      const api = createDriversApi(mockFetch);

      const result = await api.create({
        name: 'John Doe',
        identityNumber: 'P123456',
        phone: '1234567890',
      });

      expect(result.id).toBe(1);
      expect(result.name).toBe('John Doe');

      const [url, opts] = (mockFetch as any).mock.calls[0];
      expect(url).toContain('/api/drivers');
      expect(opts.method).toBe('POST');
      expect(JSON.parse(opts.body).name).toBe('John Doe');
    });

    it('includes optional fields when provided', async () => {
      const mockFetch = createMockFetch(SAMPLE_DRIVER);
      const api = createDriversApi(mockFetch);

      await api.create({
        name: 'John Doe',
        identityNumber: 'P123456',
        gender: 'Male',
        dob: '1990-01-01',
        address: '123 Main St',
        addressCity: 'New York',
        addressState: 'NY',
        identityType: 'Passport',
        phone: '1234567890',
        email: 'john@example.com',
      });

      const body = JSON.parse((mockFetch as any).mock.calls[0][1].body);
      expect(body.gender).toBe('Male');
      expect(body.addressCity).toBe('New York');
      expect(body.email).toBe('john@example.com');
    });
  });

  describe('get', () => {
    it('calls GET /api/drivers/{id}', async () => {
      const mockFetch = createMockFetch(SAMPLE_DRIVER);
      const api = createDriversApi(mockFetch);

      const result = await api.get(1);

      expect(result.id).toBe(1);
      expect(result.status).toBe('AVAILABLE');
      const url = (mockFetch as any).mock.calls[0][0];
      expect(url).toContain('/api/drivers/1');
    });
  });

  describe('list', () => {
    it('calls GET /api/drivers', async () => {
      const mockFetch = createMockFetch([SAMPLE_DRIVER, { ...SAMPLE_DRIVER, id: 2, name: 'Jane' }]);
      const api = createDriversApi(mockFetch);

      const result = await api.list();

      expect(result).toHaveLength(2);
      expect(result[0].name).toBe('John Doe');
      expect(result[1].name).toBe('Jane');
      const url = (mockFetch as any).mock.calls[0][0];
      expect(url).toContain('/api/drivers');
    });

    it('returns empty array when no drivers', async () => {
      const mockFetch = createMockFetch([]);
      const api = createDriversApi(mockFetch);
      const result = await api.list();
      expect(result).toEqual([]);
    });
  });
});