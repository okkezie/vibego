import type { HttpClient } from './http';

/**
 * A real-time event received over the WebSocket connection.
 */
export interface RealtimeEvent {
  type: string;
  message: string;
  timestamp: string;
  [key: string]: unknown;
}

/** Callback for incoming real-time events. */
export type RealtimeEventHandler = (event: RealtimeEvent) => void;

/**
 * Realtime module — provides WebSocket-based real-time notifications via
 * STOMP-over-SockJS.
 *
 * The backend sends user-targeted messages to these STOMP destinations:
 * - `/user/queue/requests`       — request lifecycle updates (for customers)
 * - `/user/queue/orders`         — order lifecycle updates (for drivers)
 * - `/user/queue/notifications`  — new notification alerts (for drivers)
 * - `/user/queue/locations`      — location update events
 *
 * Broadcast destinations:
 * - `/topic/requests/{requestId}` — anyone watching a specific request
 * - `/topic/orders/{orderId}`     — anyone watching a specific order
 *
 * @example
 * ```ts
 * const client = createVibeGoClient({ baseUrl: 'http://localhost:8080' });
 * await client.auth.login({ username: 'john', password: 'pass' });
 *
 * // Connect to real-time updates
 * client.realtime.connect();
 *
 * // Listen for request updates
 * client.realtime.onRequestUpdate((event) => {
 *   console.log('Request update:', event);
 * });
 *
 * // Listen for order updates
 * client.realtime.onOrderUpdate((event) => {
 *   console.log('Order update:', event);
 * });
 *
 * // Clean up when done
 * client.realtime.disconnect();
 * ```
 */
export class RealtimeApi {
  private readonly http: HttpClient;
  private ws: WebSocket | null = null;
  private connected = false;
  private stompConnected = false;
  private subscriptionCounter = 0;
  private subscriptions: Map<string, { destination: string; handler: RealtimeEventHandler }> = new Map();
  private pendingSubscriptions: Array<{ destination: string; handler: RealtimeEventHandler }> = [];
  private reconnectTimer: ReturnType<typeof setTimeout> | null = null;
  private heartbeatTimer: ReturnType<typeof setInterval> | null = null;
  private onConnectCallback: (() => void) | null = null;
  private onDisconnectCallback: (() => void) | null = null;
  private onErrorCallback: ((error: unknown) => void) | null = null;

  constructor(http: HttpClient) {
    this.http = http;
  }

  // ── Connection management ─────────────────────────────────────────────

  /**
   * Connect to the WebSocket server using the current JWT token.
   * Uses SockJS-compatible transport (plain WebSocket to the SockJS endpoint).
   */
  connect(): void {
    if (this.ws) {
      return; // already connected or connecting
    }

    const token = this.http.getToken();
    // Build the SockJS WebSocket URL
    // SockJS expects: baseUrl/ws/{server}/{session}/websocket
    const httpBase = this.http.getBaseUrl();
    const wsBase = httpBase.replace(/^http/, 'ws');
    const serverId = Math.floor(Math.random() * 1000);
    const sessionId = this.generateSessionId();
    const wsUrl = `${wsBase}/ws/${serverId}/${sessionId}/websocket${token ? '?token=' + encodeURIComponent(token) : ''}`;

    this.ws = new WebSocket(wsUrl);

    this.ws.onopen = () => {
      this.connected = true;
      // SockJS sends an 'o' (open) frame first, then we send STOMP CONNECT
    };

    this.ws.onmessage = (event) => {
      this.handleSockJSFrame(event.data);
    };

    this.ws.onclose = () => {
      this.handleDisconnect();
    };

    this.ws.onerror = (error) => {
      if (this.onErrorCallback) {
        this.onErrorCallback(error);
      }
    };
  }

  /**
   * Disconnect from the WebSocket server.
   */
  disconnect(): void {
    if (this.reconnectTimer) {
      clearTimeout(this.reconnectTimer);
      this.reconnectTimer = null;
    }
    if (this.heartbeatTimer) {
      clearInterval(this.heartbeatTimer);
      this.heartbeatTimer = null;
    }
    if (this.ws) {
      // Send STOMP DISCONNECT
      if (this.stompConnected) {
        this.sendStompFrame('DISCONNECT', {}, '');
      }
      this.ws.close();
      this.ws = null;
    }
    this.connected = false;
    this.stompConnected = false;
    this.subscriptions.clear();
  }

  /** Returns true if the WebSocket connection is active and STOMP is connected. */
  isConnected(): boolean {
    return this.stompConnected;
  }

  // ── Subscription helpers ──────────────────────────────────────────────

  /**
   * Listen for request status updates (user-specific queue).
   */
  onRequestUpdate(handler: RealtimeEventHandler): () => void {
    return this.subscribe('/user/queue/requests', handler);
  }

  /**
   * Listen for order status updates (user-specific queue).
   */
  onOrderUpdate(handler: RealtimeEventHandler): () => void {
    return this.subscribe('/user/queue/orders', handler);
  }

  /**
   * Listen for new driver notifications (user-specific queue).
   */
  onNotification(handler: RealtimeEventHandler): () => void {
    return this.subscribe('/user/queue/notifications', handler);
  }

  /**
   * Watch a specific request by ID (broadcast topic).
   */
  onRequestById(requestId: number, handler: RealtimeEventHandler): () => void {
    return this.subscribe(`/topic/requests/${requestId}`, handler);
  }

  /**
   * Watch a specific order by ID (broadcast topic).
   */
  onOrderById(orderId: number, handler: RealtimeEventHandler): () => void {
    return this.subscribe(`/topic/orders/${orderId}`, handler);
  }

  /**
   * Listen for location updates (user-specific queue).
   */
  onLocationUpdate(handler: RealtimeEventHandler): () => void {
    return this.subscribe('/user/queue/locations', handler);
  }

  // ── Lifecycle callbacks ───────────────────────────────────────────────

  /** Called when the STOMP connection is established. */
  onConnect(callback: () => void): void {
    this.onConnectCallback = callback;
  }

  /** Called when the connection is lost. */
  onDisconnect(callback: () => void): void {
    this.onDisconnectCallback = callback;
  }

  /** Called on connection errors. */
  onError(callback: (error: unknown) => void): void {
    this.onErrorCallback = callback;
  }

  // ── Internal STOMP implementation ─────────────────────────────────────

  private subscribe(destination: string, handler: RealtimeEventHandler): () => void {
    if (this.stompConnected) {
      const subId = this.doSubscribe(destination, handler);
      return () => this.doUnsubscribe(subId);
    } else {
      // Queue for when connection is established
      this.pendingSubscriptions.push({ destination, handler });
      // Return an unsubscribe function that removes from pending or active
      const entry = this.pendingSubscriptions[this.pendingSubscriptions.length - 1];
      return () => {
        const idx = this.pendingSubscriptions.indexOf(entry);
        if (idx >= 0) {
          this.pendingSubscriptions.splice(idx, 1);
        }
        // Also check active subscriptions
        for (const [subId, sub] of this.subscriptions) {
          if (sub.destination === destination && sub.handler === handler) {
            this.doUnsubscribe(subId);
            break;
          }
        }
      };
    }
  }

  private doSubscribe(destination: string, handler: RealtimeEventHandler): string {
    const subId = 'sub-' + (++this.subscriptionCounter);
    this.subscriptions.set(subId, { destination, handler });
    this.sendStompFrame('SUBSCRIBE', { id: subId, destination }, '');
    return subId;
  }

  private doUnsubscribe(subId: string): void {
    if (this.subscriptions.has(subId)) {
      this.sendStompFrame('UNSUBSCRIBE', { id: subId }, '');
      this.subscriptions.delete(subId);
    }
  }

  private handleSockJSFrame(data: string): void {
    if (!data || data.length === 0) return;

    const type = data[0];

    switch (type) {
      case 'o': // SockJS open frame
        this.sendStompConnect();
        break;

      case 'h': // SockJS heartbeat
        break;

      case 'a': // SockJS message array
        try {
          const messages: string[] = JSON.parse(data.substring(1));
          for (const msg of messages) {
            this.handleStompFrame(msg);
          }
        } catch {
          // ignore parse errors
        }
        break;

      case 'c': // SockJS close frame
        this.handleDisconnect();
        break;
    }
  }

  private sendStompConnect(): void {
    this.sendStompFrame('CONNECT', {
      'accept-version': '1.2',
      'heart-beat': '10000,10000',
    }, '');
  }

  private handleStompFrame(raw: string): void {
    // Parse STOMP frame: COMMAND\nheader:value\n...\n\nbody\0
    const nullIdx = raw.indexOf('\0');
    const frame = nullIdx >= 0 ? raw.substring(0, nullIdx) : raw;
    const headerEnd = frame.indexOf('\n\n');

    let command: string;
    const headers: Record<string, string> = {};
    let body = '';

    if (headerEnd >= 0) {
      const headerPart = frame.substring(0, headerEnd);
      body = frame.substring(headerEnd + 2);
      const lines = headerPart.split('\n');
      command = lines[0];
      for (let i = 1; i < lines.length; i++) {
        const colonIdx = lines[i].indexOf(':');
        if (colonIdx > 0) {
          headers[lines[i].substring(0, colonIdx)] = lines[i].substring(colonIdx + 1);
        }
      }
    } else {
      command = frame.split('\n')[0];
    }

    switch (command) {
      case 'CONNECTED':
        this.stompConnected = true;
        // Start heartbeat
        this.heartbeatTimer = setInterval(() => {
          if (this.ws && this.ws.readyState === WebSocket.OPEN) {
            this.ws.send('["\\n"]');
          }
        }, 10000);
        // Process pending subscriptions
        for (const pending of this.pendingSubscriptions) {
          this.doSubscribe(pending.destination, pending.handler);
        }
        this.pendingSubscriptions = [];
        if (this.onConnectCallback) this.onConnectCallback();
        break;

      case 'MESSAGE': {
        const subId = headers['subscription'];
        const sub = subId ? this.subscriptions.get(subId) : undefined;
        if (sub && body) {
          try {
            const event: RealtimeEvent = JSON.parse(body);
            sub.handler(event);
          } catch {
            // non-JSON body — wrap it
            sub.handler({ type: 'RAW', message: body, timestamp: new Date().toISOString() });
          }
        }
        break;
      }

      case 'ERROR':
        if (this.onErrorCallback) {
          this.onErrorCallback(new Error(headers['message'] || body || 'STOMP error'));
        }
        break;
    }
  }

  private sendStompFrame(command: string, headers: Record<string, string>, body: string): void {
    if (!this.ws || this.ws.readyState !== WebSocket.OPEN) return;

    let frame = command + '\n';
    for (const [key, value] of Object.entries(headers)) {
      frame += key + ':' + value + '\n';
    }
    frame += '\n' + body + '\0';

    // SockJS requires messages to be sent as JSON-encoded string arrays
    this.ws.send(JSON.stringify([frame]));
  }

  private handleDisconnect(): void {
    this.connected = false;
    this.stompConnected = false;
    this.ws = null;
    if (this.heartbeatTimer) {
      clearInterval(this.heartbeatTimer);
      this.heartbeatTimer = null;
    }
    if (this.onDisconnectCallback) this.onDisconnectCallback();
  }

  private generateSessionId(): string {
    const chars = 'abcdefghijklmnopqrstuvwxyz0123456789';
    let result = '';
    for (let i = 0; i < 8; i++) {
      result += chars[Math.floor(Math.random() * chars.length)];
    }
    return result;
  }
}