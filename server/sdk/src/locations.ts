import type { HttpClient } from './http';
import type { LocationPayload, LocationRecord } from './types';
import { VibeGoError } from './http';
import { ensureLatitude, ensureLongitude, ensurePositive } from './validation';

export class LocationsApi {
  constructor(private readonly http: HttpClient) {}

  async record(payload: LocationPayload): Promise<LocationRecord> {
    if (!payload.userId && !payload.driverId) {
      throw new VibeGoError({
        status: 400,
        statusText: 'Bad Request',
        url: 'location',
        body: { message: 'userId or driverId is required.' },
      });
    }
    ensureLatitude(payload.latitude, 'latitude');
    ensureLongitude(payload.longitude, 'longitude');
    if (payload.userId) {
      ensurePositive(payload.userId, 'userId');
    }
    if (payload.driverId) {
      ensurePositive(payload.driverId, 'driverId');
    }
    return this.http.post<LocationRecord>('/api/locations', payload);
  }

  async getLatestForUser(userId: number): Promise<LocationRecord> {
    ensurePositive(userId, 'userId');
    return this.http.get<LocationRecord>(`/api/locations/users/${userId}/latest`);
  }

  async getHistoryForUser(userId: number): Promise<LocationRecord[]> {
    ensurePositive(userId, 'userId');
    return this.http.get<LocationRecord[]>(`/api/locations/users/${userId}/history`);
  }

  async getLatestForDriver(driverId: number): Promise<LocationRecord> {
    ensurePositive(driverId, 'driverId');
    return this.http.get<LocationRecord>(`/api/locations/drivers/${driverId}/latest`);
  }

  async getHistoryForDriver(driverId: number): Promise<LocationRecord[]> {
    ensurePositive(driverId, 'driverId');
    return this.http.get<LocationRecord[]>(`/api/locations/drivers/${driverId}/history`);
  }
}
