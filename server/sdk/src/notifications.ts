import type { HttpClient } from './http';
import type { Notification } from './types';
import { ensurePositive } from './validation';

/**
 * Notifications module — retrieve pending driver notifications and respond
 * to delivery request assignments (accept / decline).
 *
 * This is the primary interface for **driver-side** request actioning.
 *
 * @example
 * ```ts
 * // Get pending notifications for a driver
 * const pending = await client.notifications.getPending(driverId);
 *
 * // Accept a delivery request
 * await client.notifications.respond(notificationId, { accept: true, driverId });
 *
 * // Decline a delivery request
 * await client.notifications.respond(notificationId, { accept: false, driverId });
 * ```
 */
export class NotificationsApi {
  constructor(private readonly http: HttpClient) {}

  /**
   * Get all pending notifications for a driver.
   *
   * These are delivery request assignments waiting for the driver to accept
   * or decline.
   *
   * @param driverId - The driver's ID.
   * @returns An array of pending notifications.
   */
  async getPending(driverId: number): Promise<Notification[]> {
    ensurePositive(driverId, 'driverId');
    return this.http.get<Notification[]>(`/api/notifications/driver/${driverId}`);
  }

  /**
   * Respond to a notification — accept or decline a delivery request.
   *
   * When a driver **accepts**, the system creates an order and assigns the
   * delivery. When a driver **declines**, the notification is marked as declined.
   *
   * @param notificationId - The notification ID to respond to.
   * @param options - Response options.
   * @param options.accept - `true` to accept, `false` to decline.
   * @param options.driverId - The driver's ID.
   * @returns The updated notification.
   */
  async respond(
    notificationId: number,
    options: { accept: boolean; driverId: number },
  ): Promise<Notification> {
    ensurePositive(notificationId, 'notificationId');
    ensurePositive(options.driverId, 'driverId');
    // The backend expects @RequestParam query parameters on a POST endpoint
    const queryParams = `accept=${options.accept}&driverId=${options.driverId}`;
    return this.http.post<Notification>(
      `/api/notifications/${notificationId}/respond?${queryParams}`,
    );
  }
}