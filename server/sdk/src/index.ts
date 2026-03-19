/**
 * @vibego/logistics-sdk
 *
 * TypeScript SDK for the VibeGo Logistics API.
 *
 * @example
 * ```ts
 * import { createVibeGoClient } from '@vibego/logistics-sdk';
 *
 * const client = createVibeGoClient({ baseUrl: 'http://localhost:8080' });
 *
 * // Login
 * await client.auth.login({ username: 'john', password: 'secret' });
 *
 * // Create a delivery request
 * const request = await client.requests.create({ ... });
 *
 * // Get order details
 * const order = await client.orders.get(orderId);
 * ```
 *
 * @packageDocumentation
 */

// ── Main client ──────────────────────────────────────────────────────────────
export { VibeGoClient, createVibeGoClient } from './client';

// ── API modules (for advanced usage / extension) ─────────────────────────────
export { AuthApi } from './auth';
export { RequestsApi } from './requests';
export { OrdersApi } from './orders';
export { DriversApi } from './drivers';
export { LocationsApi } from './locations';
export { UsersApi } from './users';
export { NotificationsApi } from './notifications';
export { VehiclesApi } from './vehicles';
export { RealtimeApi } from './realtime';
export type { RealtimeEvent, RealtimeEventHandler } from './realtime';

// ── HTTP layer ───────────────────────────────────────────────────────────────
export { HttpClient, VibeGoError } from './http';

// ── Types & Enums ────────────────────────────────────────────────────────────
export {
  // Enums
  RequestStatus,
  OrderStatus,
  NotificationStatus,
  DriverStatus,
  VehicleStatus,

  // Auth types
  type RegisterUserPayload,
  type LoginPayload,
  type LoginResponse,
  type User,
  type LocationUpdateEvent,

  // Request types
  type CreateRequestPayload,
  type DeliveryRequest,

  // Order types
  type CreateOrderPayload,
  type Order,

  // Notification types
  type Notification,

  // Location types
  type LocationPayload,
  type LocationRecord,

  // Driver types
  type CreateDriverPayload,
  type Driver,

  // Vehicle types
  type CreateVehiclePayload,
  type Vehicle,

  // HATEOAS
  type HateoasLink,
  type EntityModel,

  // Config
  type VibeGoConfig,
  type VibeGoErrorDetail,
} from './types';