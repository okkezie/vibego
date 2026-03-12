import type { HttpClient } from './http';
import type { CreateOrderPayload, Order } from './types';
import { ensurePositive } from './validation';

/**
 * Orders module — create, retrieve, and manage delivery orders.
 *
 * An order is created after a driver accepts a delivery request. It tracks the
 * actual fulfilment of the delivery.
 *
 * @example
 * ```ts
 * // Get order details
 * const order = await client.orders.get(orderId);
 *
 * // Cancel an order
 * const cancelled = await client.orders.cancel(orderId);
 *
 * // Get all orders for a specific driver
 * const driverOrders = await client.orders.getByDriver(driverId);
 * ```
 */
export class OrdersApi {
  constructor(private readonly http: HttpClient) {}

  /**
   * Create a new order for a delivery request.
   *
   * @param payload - Order details including requestId, vehicleId, and driverId.
   * @returns The created order.
   */
  async create(payload: CreateOrderPayload): Promise<Order> {
    ensurePositive(payload.requestId, 'requestId');
    ensurePositive(payload.vehicleId, 'vehicleId');
    ensurePositive(payload.driverId, 'driverId');
    return this.http.post<Order>('/api/orders', payload);
  }

  /**
   * Get the full details of an order by its ID.
   *
   * @param orderId - The order ID.
   * @returns The order entity.
   */
  async get(orderId: number): Promise<Order> {
    ensurePositive(orderId, 'orderId');
    return this.http.get<Order>(`/api/orders/${orderId}`);
  }

  /**
   * Cancel an existing order.
   *
   * This will also update the associated delivery request status to `CANCELLED`.
   *
   * @param orderId - The order ID to cancel.
   * @returns The cancelled order with updated status.
   */
  async cancel(orderId: number): Promise<Order> {
    ensurePositive(orderId, 'orderId');
    return this.http.post<Order>(`/api/orders/${orderId}/cancel`);
  }

  /**
   * Get all accepted orders assigned to a specific driver.
   *
   * @param driverId - The driver's ID.
   * @returns An array of orders for the driver.
   */
  async getByDriver(driverId: number): Promise<Order[]> {
    ensurePositive(driverId, 'driverId');
    return this.http.get<Order[]>(`/api/orders/driver/${driverId}`);
  }
}