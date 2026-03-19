import type { HttpClient } from './http';
import type { CreateDriverPayload, Driver } from './types';
import { ensurePositive, ensureString } from './validation';

/**
 * Drivers module — manage driver profiles.
 *
 * @example
 * ```ts
 * // Create a driver profile
 * const driver = await client.drivers.create({
 *   name: 'Jane Doe',
 *   identityNumber: 'ID-123456',
 *   phone: '+1234567890',
 * });
 *
 * // Get driver details
 * const details = await client.drivers.get(driver.id);
 *
 * // List all drivers
 * const all = await client.drivers.list();
 * ```
 */
export class DriversApi {
  constructor(private readonly http: HttpClient) {}

  /**
   * Create a new driver profile.
   *
   * @param payload - Driver details.
   * @returns The created driver entity.
   */
  async create(payload: CreateDriverPayload): Promise<Driver> {
    ensureString(payload.name, 'name');
    ensureString(payload.identityNumber, 'identityNumber');
    return this.http.post<Driver>('/api/drivers', payload);
  }

  /**
   * Get a driver by ID.
   *
   * @param driverId - The driver's ID.
   * @returns The driver entity.
   */
  async get(driverId: number): Promise<Driver> {
    ensurePositive(driverId, 'driverId');
    return this.http.get<Driver>(`/api/drivers/${driverId}`);
  }

  /**
   * List all registered drivers.
   *
   * @returns An array of driver entities.
   */
  async list(): Promise<Driver[]> {
    return this.http.get<Driver[]>('/api/drivers');
  }
}