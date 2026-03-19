// ─── Enums ──────────────────────────────────────────────────────────────────

/** Status of a delivery request through its lifecycle. */
export enum RequestStatus {
  PENDING = 'PENDING',
  PROCESSING = 'PROCESSING',
  DRIVERS_NOTIFIED = 'DRIVERS_NOTIFIED',
  DRIVER_ACCEPTED = 'DRIVER_ACCEPTED',
  ORDER_CREATED = 'ORDER_CREATED',
  IN_TRANSIT = 'IN_TRANSIT',
  DELIVERED = 'DELIVERED',
  CANCELLED = 'CANCELLED',
  FAILED = 'FAILED',
}

/** Status of an order through its lifecycle. */
export enum OrderStatus {
  PENDING = 'PENDING',
  ACCEPTED = 'ACCEPTED',
  IN_PROGRESS = 'IN_PROGRESS',
  COMPLETED = 'COMPLETED',
  CANCELLED = 'CANCELLED',
  FAILED = 'FAILED',
}

/** Status of a driver notification. */
export enum NotificationStatus {
  PENDING = 'PENDING',
  ACCEPTED = 'ACCEPTED',
  DECLINED = 'DECLINED',
  EXPIRED = 'EXPIRED',
}

/** Driver availability status. */
export enum DriverStatus {
  AVAILABLE = 'AVAILABLE',
  BUSY = 'BUSY',
  OFFLINE = 'OFFLINE',
  VERIFIED = 'VERIFIED',
  SUSPENDED = 'SUSPENDED',
}

/** Vehicle availability status. */
export enum VehicleStatus {
  AVAILABLE = 'AVAILABLE',
  IN_USE = 'IN_USE',
  MAINTENANCE = 'MAINTENANCE',
  OUT_OF_SERVICE = 'OUT_OF_SERVICE',
}

// ─── DTOs / Payloads ────────────────────────────────────────────────────────

/** Payload for registering a new user. */
export interface RegisterUserPayload {
  username: string;
  password: string;
  email: string;
  /** Role of the user: "USER", "DRIVER", or "ADMIN". */
  role?: string;
}

/** Payload for logging in. */
export interface LoginPayload {
  username: string;
  password: string;
  vehicleId?: number;
}

/** Response from a successful login. */
export interface LoginResponse {
  token: string;
  username: string;
  role: string;
  userId?: number;
  vehicleId?: number | null;
}

/** User entity returned from the API. */
export interface User {
  id: number;
  username: string;
  email: string;
  role: string;
  currentLatitude?: number | null;
  currentLongitude?: number | null;
  locationUpdatedAt?: string | null;
  createdAt: string;
}

export interface LocationUpdateEvent {
  type: string;
  message: string;
  timestamp: string;
  userId?: number | null;
  driverId?: number | null;
  vehicleId?: number | null;
  latitude: number;
  longitude: number;
  recordedAt: string;
}

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  errors?: Record<string, string> | null;
  timestamp: string;
}

export interface LocationPayload {
  userId?: number;
  driverId?: number;
  vehicleId?: number;
  latitude: number;
  longitude: number;
  active?: boolean;
}

export interface LocationRecord {
  id: number;
  userId: number | null;
  driverId: number | null;
  vehicleId: number | null;
  latitude: number;
  longitude: number;
  active: boolean;
  recordedAt: string;
}

// ─── Request (package delivery request) ─────────────────────────────────────

/** Payload for creating a new delivery request. */
export interface CreateRequestPayload {
  userId: string;
  packageType: string;
  weight: number;
  fragility?: boolean;
  description?: string;
  urgency: string;
  category: string;
  pickupLocation: string;
  pickupLatitude?: number | null;
  pickupLongitude?: number | null;
  deliveryLocation: string;
  deliveryLatitude?: number | null;
  deliveryLongitude?: number | null;
  callbackUrl?: string;
}

/** A delivery request returned from the API. */
export interface DeliveryRequest {
  id: number;
  userId: string;
  packageType: string;
  weight: number;
  fragility: boolean | null;
  description: string | null;
  urgency: string;
  category: string;
  pickupLocation: string;
  pickupLatitude: number | null;
  pickupLongitude: number | null;
  deliveryLocation: string;
  deliveryLatitude: number | null;
  deliveryLongitude: number | null;
  orderId: number | null;
  status: RequestStatus;
  driversNotified: number | null;
  driversAccepted: number | null;
  driversFound: number | null;
  callbackUrl: string | null;
  notifiedDrivers: number[] | null;
  createdAt: string;
  updatedAt: string;
}

// ─── Order ──────────────────────────────────────────────────────────────────

/** Payload for creating a new order. */
export interface CreateOrderPayload {
  requestId: number;
  vehicleId: number;
  driverId: number;
  status?: OrderStatus;
}

/** An order returned from the API. */
export interface Order {
  id: number;
  requestId: number;
  vehicleId: number;
  driverId: number;
  status: OrderStatus;
  createdAt: string;
  updatedAt: string;
}

// ─── Notification ───────────────────────────────────────────────────────────

/** A notification returned from the API. */
export interface Notification {
  id: number;
  driverId: number;
  requestId: number;
  message: string;
  type: string | null;
  status: NotificationStatus;
  createdAt: string;
  expiresAt: string | null;
}

// ─── Driver ─────────────────────────────────────────────────────────────────

/** Payload for creating a new driver. */
export interface CreateDriverPayload {
  name: string;
  gender?: string;
  dob?: string;
  address?: string;
  addressCity?: string;
  addressState?: string;
  identityType?: string;
  identityNumber: string;
  educationLevel?: string;
  phone?: string;
  email?: string;
  userId?: number;
}

/** A driver entity returned from the API. */
export interface Driver {
  id: number;
  name: string;
  gender: string | null;
  dob: string | null;
  address: string | null;
  addressCity: string | null;
  addressState: string | null;
  identityType: string | null;
  identityNumber: string;
  identityVerified: boolean;
  addressVerified: boolean;
  educationLevel: string | null;
  educationVerified: boolean;
  phone: string | null;
  email: string | null;
  userId: number | null;
  status: DriverStatus;
  createdAt: string;
  updatedAt: string;
}

// ─── Vehicle ────────────────────────────────────────────────────────────────

/** Payload for creating a new vehicle. */
export interface CreateVehiclePayload {
  name: string;
  capacity?: number;
  make?: string;
  model?: string;
  year?: number;
  condition?: string;
  type?: string;
}

/** A vehicle entity returned from the API. */
export interface Vehicle {
  id: number;
  name: string;
  capacity: number | null;
  make: string | null;
  model: string | null;
  year: number | null;
  condition: string | null;
  type: string | null;
  status: VehicleStatus;
  currentLatitude?: number | null;
  currentLongitude?: number | null;
  locationUpdatedAt?: string | null;
  createdAt: string;
  updatedAt: string;
}

// ─── HATEOAS wrapper ────────────────────────────────────────────────────────

/** A HATEOAS link returned by Spring HATEOAS. */
export interface HateoasLink {
  href: string;
  rel?: string;
  type?: string;
}

/**
 * Spring HATEOAS wraps entities in an `EntityModel` with `_links`.
 * The SDK unwraps these automatically so consumers get clean objects,
 * but this type is used internally.
 */
export interface EntityModel<T> extends Record<string, unknown> {
  _links?: Record<string, HateoasLink>;
  // All properties of T are spread at top level by Spring HATEOAS
}

// ─── SDK configuration ──────────────────────────────────────────────────────

/** Configuration options for the VibeGo SDK client. */
export interface VibeGoConfig {
  /** Base URL of the VibeGo Logistics API (e.g. "http://localhost:8080"). */
  baseUrl: string;
  /**
   * Optional JWT token. If provided, it will be sent as a Bearer token
   * with every authenticated request. Can also be set later via `client.setToken()`.
   */
  token?: string;
  /**
   * Optional custom fetch implementation. Defaults to the global `fetch`.
   * Useful for server-side environments (Node 16/17) where you may need
   * to supply `node-fetch` or `undici`.
   */
  fetch?: typeof fetch;
}

// ─── Error ──────────────────────────────────────────────────────────────────

/** Structured error thrown by the SDK on non-2xx responses. */
export interface VibeGoErrorDetail {
  status: number;
  statusText: string;
  url: string;
  body: unknown;
}