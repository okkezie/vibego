import type { HttpClient } from './http';
import type { CreateRequestPayload, DeliveryRequest, RequestStatus } from './types';
import { ensureNumber, ensurePositive, ensureString } from './validation';

/**
 * Delivery Requests module — create and track package delivery requests.
 *
 * @example
 * ```ts
 * // Create a delivery request
 * const request = await client.requests.create({
 *   userId: 'user-42',
 *   packageType: 'electronics',
 *   weight: 5.5,
 *   urgency: 'high',
 *   category: 'fragile',
 *   pickupLocation: '123 Main St',
 *   deliveryLocation: '456 Oak Ave',
 * });
 *
 * // Check request status
 * const status = await client.requests.getStatus(request.id);
 * ```
 */
export class RequestsApi {
  constructor(private readonly http: HttpClient) {}

  /**
   * Create a new package delivery request.
   *
   * The backend will automatically find suitable vehicles and notify available
   * drivers. The returned request will initially have `PENDING` status.
   *
   * @param payload - Package and delivery details.
   * @returns The created delivery request with its assigned ID and status.
   */
  async create(payload: CreateRequestPayload): Promise<DeliveryRequest> {
    ensureString(payload.userId, 'userId');
    ensureString(payload.packageType, 'packageType');
    ensureNumber(payload.weight, 'weight');
    ensureString(payload.urgency, 'urgency');
    ensureString(payload.category, 'category');
    ensureString(payload.pickupLocation, 'pickupLocation');
    ensureString(payload.deliveryLocation, 'deliveryLocation');
    if (payload.pickupLatitude !== null && payload.pickupLatitude !== undefined) {
      ensureNumber(payload.pickupLatitude, 'pickupLatitude');
    }
    if (payload.pickupLongitude !== null && payload.pickupLongitude !== undefined) {
      ensureNumber(payload.pickupLongitude, 'pickupLongitude');
    }
    if (payload.deliveryLatitude !== null && payload.deliveryLatitude !== undefined) {
      ensureNumber(payload.deliveryLatitude, 'deliveryLatitude');
    }
    if (payload.deliveryLongitude !== null && payload.deliveryLongitude !== undefined) {
      ensureNumber(payload.deliveryLongitude, 'deliveryLongitude');
    }
    return this.http.post<DeliveryRequest>('/api/requests', payload);
  }

  /**
   * Get the current status and full details of a delivery request.
   *
   * @param requestId - The ID of the delivery request.
   * @returns The delivery request with current status.
   */
  async getStatus(requestId: number): Promise<DeliveryRequest> {
    ensurePositive(requestId, 'requestId');
    return this.http.get<DeliveryRequest>(`/api/requests/${requestId}/status`);
  }

  /**
   * Update the status of a delivery request.
   *
   * Typically used by drivers or the system to advance the request through
   * its lifecycle (e.g. `PROCESSING` → `IN_TRANSIT` → `DELIVERED`).
   *
   * @param requestId - The ID of the delivery request.
   * @param status - The new status to set.
   * @returns The updated delivery request.
   */
  async updateStatus(requestId: number, status: RequestStatus): Promise<DeliveryRequest> {
    ensurePositive(requestId, 'requestId');
    ensureString(status, 'status');
    return this.http.patch<DeliveryRequest>(
      `/api/requests/${requestId}/status`,
      undefined,
      { status },
    );
  }

  /**
   * List all delivery requests.
   *
   * @returns An array of delivery requests.
   */
  async list(): Promise<DeliveryRequest[]> {
    return this.http.get<DeliveryRequest[]>('/api/requests');
  }
}