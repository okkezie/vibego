import { HttpClient } from './http';
import { AuthApi } from './auth';
import { RequestsApi } from './requests';
import { OrdersApi } from './orders';
import { DriversApi } from './drivers';
import { NotificationsApi } from './notifications';
import { VehiclesApi } from './vehicles';
import { RealtimeApi } from './realtime';
import { LocationsApi } from './locations';
import { UsersApi } from './users';
import type { VibeGoConfig } from './types';

/**
 * The main VibeGo Logistics SDK client.
 *
 * Provides namespaced access to every API domain:
 *
 * | Module              | Description                                              |
 * | ------------------- | -------------------------------------------------------- |
 * | `client.auth`           | User registration, login, token management           |
 * | `client.requests`       | Package delivery request creation & tracking         |
 * | `client.orders`         | Order details, cancellation, driver order listing    |
 * | `client.drivers`        | Driver profile management                            |
 * | `client.notifications`  | Driver pending requests & accept / decline           |
 * | `client.vehicles`       | Vehicle fleet management                              |
 * | `client.realtime`       | WebSocket real-time notifications                     |
 * | `client.locations`      | Location tracking (user/driver positions)             |
 * | `client.users`          | User profile retrieval                                |
 *
 * @example
 * ```ts
 * import { createVibeGoClient } from '@vibego/logistics-sdk';
 *
 * const client = createVibeGoClient({
 *   baseUrl: 'http://localhost:8080',
 * });
 *
 * // Register & login
 * await client.auth.register({ username: 'john', password: 'pass', email: 'john@ex.com' });
 * const { token } = await client.auth.login({ username: 'john', password: 'pass' });
 * // token is auto-stored — all subsequent calls are authenticated
 *
 * // Create a delivery request
 * const req = await client.requests.create({
 *   userId: 'john',
 *   packageType: 'electronics',
 *   weight: 2.5,
 *   urgency: 'high',
 *   category: 'fragile',
 *   pickupLocation: '123 Main St',
 *   deliveryLocation: '456 Oak Ave',
 * });
 * ```
 */
export class VibeGoClient {
  /** Authentication — register, login, logout, token management. */
  public readonly auth: AuthApi;
  /** Package delivery requests — create, track status, list. */
  public readonly requests: RequestsApi;
  /** Orders — get details, cancel, list by driver. */
  public readonly orders: OrdersApi;
  /** Drivers — create profiles, get details, list. */
  public readonly drivers: DriversApi;
  /** Notifications — get pending driver requests, accept / decline. */
  public readonly notifications: NotificationsApi;
  /** Vehicles — register, get details, list fleet. */
  public readonly vehicles: VehiclesApi;
  /** Real-time — WebSocket-based live notifications for requests, orders, and driver alerts. */
  public readonly realtime: RealtimeApi;
  /** Locations — record and fetch user/driver locations. */
  public readonly locations: LocationsApi;
  /** Users — retrieve user profiles. */
  public readonly users: UsersApi;

  constructor(config: VibeGoConfig) {
    const http = new HttpClient(config);

    this.auth = new AuthApi(http);
    this.requests = new RequestsApi(http);
    this.orders = new OrdersApi(http);
    this.drivers = new DriversApi(http);
    this.notifications = new NotificationsApi(http);
    this.vehicles = new VehiclesApi(http);
    this.realtime = new RealtimeApi(http);
    this.locations = new LocationsApi(http);
    this.users = new UsersApi(http);
  }
}

/**
 * Create a new VibeGo Logistics SDK client.
 *
 * This is the recommended entry point for using the SDK.
 *
 * @param config - Client configuration (at minimum `baseUrl`).
 * @returns A fully-configured {@link VibeGoClient} instance.
 *
 * @example
 * ```ts
 * import { createVibeGoClient } from '@vibego/logistics-sdk';
 *
 * const client = createVibeGoClient({ baseUrl: 'http://localhost:8080' });
 * ```
 */
export function createVibeGoClient(config: VibeGoConfig): VibeGoClient {
  return new VibeGoClient(config);
}