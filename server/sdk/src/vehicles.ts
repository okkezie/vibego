import type { HttpClient } from './http';
import type { CreateVehiclePayload, Vehicle } from './types';
import { ensurePositive, ensureString } from './validation';

/**
 * Vehicles module — manage the fleet of delivery vehicles.
 *
 * @example
 * ```ts
 * // Register a new vehicle
 * const vehicle = await client.vehicles.create({
 *   name: 'Delivery Van #1',
 *   capacity: 500,
 *   type: 'VAN',
 * });
 *
 * // Get vehicle details
 * const details = await client.vehicles.get(vehicle.id);
 *
 * // List all vehicles
 * const fleet = await client.vehicles.list();
 * ```
 */
export class VehiclesApi {
  constructor(private readonly http: HttpClient) {}

  /**
   * Register a new vehicle.
   *
   * @param payload - Vehicle details.
   * @returns The created vehicle entity.
   */
  async create(payload: CreateVehiclePayload): Promise<Vehicle> {
    ensureString(payload.name, 'name');
    return this.http.post<Vehicle>('/api/vehicles', payload);
  }

  /**
   * Get a vehicle by ID.
   *
   * @param vehicleId - The vehicle's ID.
   * @returns The vehicle entity.
   */
  async get(vehicleId: number): Promise<Vehicle> {
    ensurePositive(vehicleId, 'vehicleId');
    return this.http.get<Vehicle>(`/api/vehicles/${vehicleId}`);
  }

  /**
   * List all registered vehicles.
   *
   * @returns An array of vehicle entities.
   */
  async list(): Promise<Vehicle[]> {
    return this.http.get<Vehicle[]>('/api/vehicles');
  }
}