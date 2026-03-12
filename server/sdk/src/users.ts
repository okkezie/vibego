import type { HttpClient } from './http';
import type { User } from './types';
import { ensurePositive } from './validation';

export class UsersApi {
  constructor(private readonly http: HttpClient) {}

  async get(userId: number): Promise<User> {
    ensurePositive(userId, 'userId');
    return this.http.get<User>(`/api/users/${userId}`);
  }

  async list(): Promise<User[]> {
    return this.http.get<User[]>('/api/users');
  }
}
