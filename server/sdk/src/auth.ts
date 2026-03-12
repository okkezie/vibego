import type { HttpClient } from './http';
import type { LoginPayload, LoginResponse, RegisterUserPayload, User } from './types';
import { ensureString } from './validation';

/**
 * Authentication module — handles user registration and login for all roles
 * (customers, drivers, admins).
 *
 * After a successful `login()`, the JWT token is automatically stored in the
 * SDK client so all subsequent requests are authenticated.
 *
 * @example
 * ```ts
 * const client = createVibeGoClient({ baseUrl: 'http://localhost:8080' });
 *
 * // Register a new customer
 * const user = await client.auth.register({
 *   username: 'john',
 *   password: 's3cret',
 *   email: 'john@example.com',
 *   role: 'USER',
 * });
 *
 * // Login (token is stored automatically)
 * const session = await client.auth.login({ username: 'john', password: 's3cret' });
 * console.log(session.token);
 * ```
 */
export class AuthApi {
  constructor(private readonly http: HttpClient) {}

  /**
   * Register a new user account.
   *
   * @param payload - User registration details (username, password, email, optional role).
   * @returns The created user entity.
   */
  async register(payload: RegisterUserPayload): Promise<User> {
    ensureString(payload.username, 'username');
    ensureString(payload.password, 'password');
    ensureString(payload.email, 'email');
    return this.http.post<User>('/api/auth/register', payload);
  }

  /**
   * Authenticate with username and password.
   *
   * On success the returned JWT token is **automatically stored** in the client
   * so that all subsequent API calls include the `Authorization: Bearer <token>` header.
   *
   * @param payload - Login credentials.
   * @returns An object containing the JWT `token`, `username`, and `role`.
   */
  async login(payload: LoginPayload): Promise<LoginResponse> {
    ensureString(payload.username, 'username');
    ensureString(payload.password, 'password');
    const response = await this.http.post<LoginResponse>('/api/auth/login', payload);
    // Auto-store the token for subsequent requests
    if (response.token) {
      this.http.setToken(response.token);
    }
    return response;
  }

  /**
   * Clear the stored JWT token, effectively logging out on the client side.
   */
  logout(): void {
    this.http.setToken(undefined);
  }

  /**
   * Manually set a JWT token (e.g. restored from localStorage).
   */
  setToken(token: string): void {
    this.http.setToken(token);
  }

  /**
   * Get the currently stored JWT token, or `undefined` if not authenticated.
   */
  getToken(): string | undefined {
    return this.http.getToken();
  }

  /**
   * Check whether the client currently holds a JWT token.
   */
  isAuthenticated(): boolean {
    return this.http.getToken() !== undefined;
  }
}