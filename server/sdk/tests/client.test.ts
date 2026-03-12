import { describe, it, expect } from 'vitest';
import { createVibeGoClient, VibeGoClient } from '../src/client';
import { AuthApi } from '../src/auth';
import { RequestsApi } from '../src/requests';
import { OrdersApi } from '../src/orders';
import { DriversApi } from '../src/drivers';
import { NotificationsApi } from '../src/notifications';
import { VehiclesApi } from '../src/vehicles';
import { RealtimeApi } from '../src/realtime';
import { createMockFetch } from './mock-fetch';

describe('VibeGoClient', () => {
  const config = { baseUrl: 'http://localhost:8080', fetch: createMockFetch({}) };

  it('createVibeGoClient returns a VibeGoClient instance', () => {
    const client = createVibeGoClient(config);
    expect(client).toBeInstanceOf(VibeGoClient);
  });

  it('exposes all API modules', () => {
    const client = createVibeGoClient(config);
    expect(client.auth).toBeInstanceOf(AuthApi);
    expect(client.requests).toBeInstanceOf(RequestsApi);
    expect(client.orders).toBeInstanceOf(OrdersApi);
    expect(client.drivers).toBeInstanceOf(DriversApi);
    expect(client.notifications).toBeInstanceOf(NotificationsApi);
    expect(client.vehicles).toBeInstanceOf(VehiclesApi);
    expect(client.realtime).toBeInstanceOf(RealtimeApi);
  });

  it('shares a single HttpClient across all modules (token propagation)', async () => {
    const mockFetch = createMockFetch({ token: 'shared-tok', username: 'u' });
    const client = createVibeGoClient({ baseUrl: 'http://localhost:8080', fetch: mockFetch });

    // Login sets the token via auth module
    await client.auth.login({ username: 'u', password: 'p' });
    expect(client.auth.isAuthenticated()).toBe(true);

    // Subsequent call through a different module should include the token
    await client.drivers.list();
    const driverCall = (mockFetch as any).mock.calls[1];
    expect(driverCall[1].headers['Authorization']).toBe('Bearer shared-tok');
  });

  it('logout clears the token for all modules', async () => {
    const mockFetch = createMockFetch({ token: 'tok', username: 'u' });
    const client = createVibeGoClient({ baseUrl: 'http://localhost:8080', fetch: mockFetch });

    await client.auth.login({ username: 'u', password: 'p' });
    client.auth.logout();
    expect(client.auth.isAuthenticated()).toBe(false);

    // Next request should NOT have Authorization header
    await client.vehicles.list();
    const vehicleCall = (mockFetch as any).mock.calls[1];
    expect(vehicleCall[1].headers['Authorization']).toBeUndefined();
  });

  it('accepts a pre-set token via config', async () => {
    const mockFetch = createMockFetch({});
    const client = createVibeGoClient({
      baseUrl: 'http://localhost:8080',
      token: 'pre-set-token',
      fetch: mockFetch,
    });

    expect(client.auth.isAuthenticated()).toBe(true);
    expect(client.auth.getToken()).toBe('pre-set-token');

    await client.orders.get(1);
    const headers = (mockFetch as any).mock.calls[0][1].headers;
    expect(headers['Authorization']).toBe('Bearer pre-set-token');
  });
});