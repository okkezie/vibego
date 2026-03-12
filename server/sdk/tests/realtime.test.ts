import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';
import { RealtimeApi } from '../src/realtime';
import type { RealtimeEvent } from '../src/realtime';
import { HttpClient } from '../src/http';
import { createMockFetch } from './mock-fetch';

// ── Mock WebSocket ──────────────────────────────────────────────────────────

/** Minimal WebSocket mock that simulates the SockJS framing protocol. */
class MockWebSocket {
  static readonly OPEN = 1;
  static readonly CLOSED = 3;
  static instances: MockWebSocket[] = [];

  url: string;
  readyState = MockWebSocket.OPEN;
  onopen: ((ev: unknown) => void) | null = null;
  onmessage: ((ev: { data: string }) => void) | null = null;
  onclose: (() => void) | null = null;
  onerror: ((err: unknown) => void) | null = null;
  sent: string[] = [];

  constructor(url: string) {
    this.url = url;
    MockWebSocket.instances.push(this);
    // Simulate async open
    setTimeout(() => this.onopen?.({}), 0);
  }

  send(data: string): void {
    this.sent.push(data);
  }

  close(): void {
    this.readyState = MockWebSocket.CLOSED;
    this.onclose?.();
  }

  // ── Test helpers ────────────────────────────────────────────────────

  /** Simulate receiving a SockJS open frame, then a STOMP CONNECTED response. */
  simulateSockJSOpen(): void {
    this.onmessage?.({ data: 'o' });
  }

  /** Simulate receiving a STOMP CONNECTED frame wrapped in SockJS 'a' message. */
  simulateStompConnected(): void {
    const frame = 'CONNECTED\nversion:1.2\nheart-beat:0,0\n\n\0';
    this.onmessage?.({ data: `a${JSON.stringify([frame])}` });
  }

  /** Simulate receiving a STOMP MESSAGE on a given subscription. */
  simulateStompMessage(subscriptionId: string, destination: string, body: object): void {
    const bodyStr = JSON.stringify(body);
    const frame = `MESSAGE\nsubscription:${subscriptionId}\ndestination:${destination}\ncontent-type:application/json\n\n${bodyStr}\0`;
    this.onmessage?.({ data: `a${JSON.stringify([frame])}` });
  }

  /** Simulate a STOMP ERROR frame. */
  simulateStompError(message: string): void {
    const frame = `ERROR\nmessage:${message}\n\n\0`;
    this.onmessage?.({ data: `a${JSON.stringify([frame])}` });
  }

  /** Simulate a SockJS heartbeat. */
  simulateHeartbeat(): void {
    this.onmessage?.({ data: 'h' });
  }

  /** Simulate a SockJS close frame. */
  simulateSockJSClose(): void {
    this.onmessage?.({ data: 'c' });
  }

  /** Get the last sent STOMP frame (parsed from SockJS JSON array). */
  getLastSentFrame(): string | undefined {
    if (this.sent.length === 0) return undefined;
    const raw = this.sent[this.sent.length - 1];
    try {
      const arr = JSON.parse(raw);
      return arr[0];
    } catch {
      return raw;
    }
  }

  /** Get all sent STOMP frames. */
  getAllSentFrames(): string[] {
    return this.sent.map(raw => {
      try {
        return JSON.parse(raw)[0];
      } catch {
        return raw;
      }
    });
  }
}

// ── Test setup ──────────────────────────────────────────────────────────────

function createHttpClient(token?: string): HttpClient {
  return new HttpClient({
    baseUrl: 'http://localhost:8080',
    token,
    fetch: createMockFetch({}),
  });
}

function getLastWs(): MockWebSocket {
  return MockWebSocket.instances[MockWebSocket.instances.length - 1];
}

describe('RealtimeApi', () => {
  beforeEach(() => {
    MockWebSocket.instances = [];
    (globalThis as any).WebSocket = MockWebSocket;
  });

  afterEach(() => {
    delete (globalThis as any).WebSocket;
    vi.restoreAllMocks();
  });

  // ── Construction & connection ───────────────────────────────────────

  describe('connect()', () => {
    it('creates a WebSocket with SockJS URL pattern including token', () => {
      const realtime = new RealtimeApi(createHttpClient('my-jwt'));
      realtime.connect();

      const ws = getLastWs();
      expect(ws).toBeDefined();
      expect(ws.url).toMatch(/^ws:\/\/localhost:8080\/ws\/\d+\/[a-z0-9]+\/websocket/);
      expect(ws.url).toContain('token=my-jwt');
    });

    it('creates a WebSocket without token query param when no token', () => {
      const realtime = new RealtimeApi(createHttpClient());
      realtime.connect();

      const ws = getLastWs();
      expect(ws.url).not.toContain('token=');
    });

    it('does not create a second WebSocket if already connected', () => {
      const realtime = new RealtimeApi(createHttpClient('tok'));
      realtime.connect();
      realtime.connect();

      expect(MockWebSocket.instances).toHaveLength(1);
    });

    it('sends STOMP CONNECT on SockJS open frame', () => {
      const realtime = new RealtimeApi(createHttpClient('tok'));
      realtime.connect();

      const ws = getLastWs();
      ws.simulateSockJSOpen();

      const frame = ws.getLastSentFrame();
      expect(frame).toBeDefined();
      expect(frame!.startsWith('CONNECT\n')).toBe(true);
      expect(frame).toContain('accept-version:1.2');
    });
  });

  // ── isConnected ─────────────────────────────────────────────────────

  describe('isConnected()', () => {
    it('returns false before connection', () => {
      const realtime = new RealtimeApi(createHttpClient());
      expect(realtime.isConnected()).toBe(false);
    });

    it('returns true after STOMP CONNECTED', () => {
      const realtime = new RealtimeApi(createHttpClient('tok'));
      realtime.connect();

      const ws = getLastWs();
      ws.simulateSockJSOpen();
      ws.simulateStompConnected();

      expect(realtime.isConnected()).toBe(true);
    });

    it('returns false after disconnect()', () => {
      const realtime = new RealtimeApi(createHttpClient('tok'));
      realtime.connect();

      const ws = getLastWs();
      ws.simulateSockJSOpen();
      ws.simulateStompConnected();
      realtime.disconnect();

      expect(realtime.isConnected()).toBe(false);
    });
  });

  // ── Lifecycle callbacks ─────────────────────────────────────────────

  describe('lifecycle callbacks', () => {
    it('fires onConnect callback when STOMP CONNECTED is received', () => {
      const onConnect = vi.fn();
      const realtime = new RealtimeApi(createHttpClient('tok'));
      realtime.onConnect(onConnect);
      realtime.connect();

      const ws = getLastWs();
      ws.simulateSockJSOpen();
      ws.simulateStompConnected();

      expect(onConnect).toHaveBeenCalledOnce();
    });

    it('fires onDisconnect callback when connection closes', () => {
      const onDisconnect = vi.fn();
      const realtime = new RealtimeApi(createHttpClient('tok'));
      realtime.onDisconnect(onDisconnect);
      realtime.connect();

      const ws = getLastWs();
      ws.simulateSockJSOpen();
      ws.simulateStompConnected();
      ws.simulateSockJSClose();

      expect(onDisconnect).toHaveBeenCalledOnce();
    });

    it('fires onError callback on STOMP ERROR frame', () => {
      const onError = vi.fn();
      const realtime = new RealtimeApi(createHttpClient('tok'));
      realtime.onError(onError);
      realtime.connect();

      const ws = getLastWs();
      ws.simulateSockJSOpen();
      ws.simulateStompConnected();
      ws.simulateStompError('Authentication failed');

      expect(onError).toHaveBeenCalledOnce();
      expect(onError.mock.calls[0][0]).toBeInstanceOf(Error);
      expect((onError.mock.calls[0][0] as Error).message).toContain('Authentication failed');
    });

    it('fires onError callback on WebSocket error event', () => {
      const onError = vi.fn();
      const realtime = new RealtimeApi(createHttpClient('tok'));
      realtime.onError(onError);
      realtime.connect();

      const ws = getLastWs();
      ws.onerror?.(new Error('WS connection refused'));

      expect(onError).toHaveBeenCalledOnce();
    });
  });

  // ── Subscriptions ───────────────────────────────────────────────────

  describe('subscriptions', () => {
    it('onRequestUpdate subscribes to /user/queue/requests', () => {
      const handler = vi.fn();
      const realtime = new RealtimeApi(createHttpClient('tok'));
      realtime.onRequestUpdate(handler);
      realtime.connect();

      const ws = getLastWs();
      ws.simulateSockJSOpen();
      ws.simulateStompConnected();

      const frames = ws.getAllSentFrames();
      const subFrame = frames.find(f => f.includes('SUBSCRIBE') && f.includes('/user/queue/requests'));
      expect(subFrame).toBeDefined();
    });

    it('onOrderUpdate subscribes to /user/queue/orders', () => {
      const handler = vi.fn();
      const realtime = new RealtimeApi(createHttpClient('tok'));
      realtime.onOrderUpdate(handler);
      realtime.connect();

      const ws = getLastWs();
      ws.simulateSockJSOpen();
      ws.simulateStompConnected();

      const frames = ws.getAllSentFrames();
      const subFrame = frames.find(f => f.includes('SUBSCRIBE') && f.includes('/user/queue/orders'));
      expect(subFrame).toBeDefined();
    });

    it('onNotification subscribes to /user/queue/notifications', () => {
      const handler = vi.fn();
      const realtime = new RealtimeApi(createHttpClient('tok'));
      realtime.onNotification(handler);
      realtime.connect();

      const ws = getLastWs();
      ws.simulateSockJSOpen();
      ws.simulateStompConnected();

      const frames = ws.getAllSentFrames();
      const subFrame = frames.find(f => f.includes('SUBSCRIBE') && f.includes('/user/queue/notifications'));
      expect(subFrame).toBeDefined();
    });

    it('onRequestById subscribes to /topic/requests/{id}', () => {
      const handler = vi.fn();
      const realtime = new RealtimeApi(createHttpClient('tok'));
      realtime.onRequestById(42, handler);
      realtime.connect();

      const ws = getLastWs();
      ws.simulateSockJSOpen();
      ws.simulateStompConnected();

      const frames = ws.getAllSentFrames();
      const subFrame = frames.find(f => f.includes('SUBSCRIBE') && f.includes('/topic/requests/42'));
      expect(subFrame).toBeDefined();
    });

    it('onOrderById subscribes to /topic/orders/{id}', () => {
      const handler = vi.fn();
      const realtime = new RealtimeApi(createHttpClient('tok'));
      realtime.onOrderById(7, handler);
      realtime.connect();

      const ws = getLastWs();
      ws.simulateSockJSOpen();
      ws.simulateStompConnected();

      const frames = ws.getAllSentFrames();
      const subFrame = frames.find(f => f.includes('SUBSCRIBE') && f.includes('/topic/orders/7'));
      expect(subFrame).toBeDefined();
    });

    it('queues subscriptions made before connect and activates them on STOMP CONNECTED', () => {
      const handler1 = vi.fn();
      const handler2 = vi.fn();
      const realtime = new RealtimeApi(createHttpClient('tok'));

      // Subscribe BEFORE connecting
      realtime.onRequestUpdate(handler1);
      realtime.onOrderUpdate(handler2);
      realtime.connect();

      const ws = getLastWs();
      // Before STOMP CONNECTED, no SUBSCRIBE frames should be sent
      const framesBeforeConnect = ws.getAllSentFrames();
      expect(framesBeforeConnect.filter(f => f.startsWith('SUBSCRIBE'))).toHaveLength(0);

      ws.simulateSockJSOpen();
      ws.simulateStompConnected();

      // After STOMP CONNECTED, both subscriptions should be activated
      const framesAfterConnect = ws.getAllSentFrames();
      const subFrames = framesAfterConnect.filter(f => f.startsWith('SUBSCRIBE'));
      expect(subFrames).toHaveLength(2);
    });
  });

  // ── Message delivery ────────────────────────────────────────────────

  describe('message delivery', () => {
    it('delivers STOMP MESSAGE to the correct subscription handler', () => {
      const handler = vi.fn();
      const realtime = new RealtimeApi(createHttpClient('tok'));
      realtime.connect();

      const ws = getLastWs();
      ws.simulateSockJSOpen();
      ws.simulateStompConnected();

      // Now subscribe (after connected — immediate activation)
      realtime.onRequestUpdate(handler);

      // Find the subscription ID from the sent frame
      const subFrame = ws.getAllSentFrames().find(f => f.startsWith('SUBSCRIBE') && f.includes('/user/queue/requests'));
      const subIdMatch = subFrame?.match(/id:(sub-\d+)/);
      const subId = subIdMatch?.[1];
      expect(subId).toBeDefined();

      // Simulate a message arriving on that subscription
      const event: RealtimeEvent = {
        type: 'REQUEST_UPDATE',
        message: 'Request #1 status updated',
        timestamp: '2024-01-01T00:00:00',
        requestId: 1,
        status: 'PROCESSING',
      };
      ws.simulateStompMessage(subId!, '/user/queue/requests', event);

      expect(handler).toHaveBeenCalledOnce();
      expect(handler.mock.calls[0][0]).toEqual(event);
    });

    it('delivers messages to the correct handler when multiple subscriptions exist', () => {
      const requestHandler = vi.fn();
      const orderHandler = vi.fn();
      const realtime = new RealtimeApi(createHttpClient('tok'));
      realtime.connect();

      const ws = getLastWs();
      ws.simulateSockJSOpen();
      ws.simulateStompConnected();

      realtime.onRequestUpdate(requestHandler);
      realtime.onOrderUpdate(orderHandler);

      // Find subscription IDs
      const frames = ws.getAllSentFrames();
      const reqSubFrame = frames.find(f => f.includes('/user/queue/requests'));
      const ordSubFrame = frames.find(f => f.includes('/user/queue/orders'));
      const reqSubId = reqSubFrame?.match(/id:(sub-\d+)/)?.[1];
      const ordSubId = ordSubFrame?.match(/id:(sub-\d+)/)?.[1];

      // Send a request message
      ws.simulateStompMessage(reqSubId!, '/user/queue/requests', {
        type: 'REQUEST_UPDATE',
        message: 'Request updated',
        timestamp: '2024-01-01T00:00:00',
      });

      // Send an order message
      ws.simulateStompMessage(ordSubId!, '/user/queue/orders', {
        type: 'ORDER_UPDATE',
        message: 'Order updated',
        timestamp: '2024-01-01T00:00:00',
      });

      expect(requestHandler).toHaveBeenCalledOnce();
      expect(orderHandler).toHaveBeenCalledOnce();
      expect(requestHandler.mock.calls[0][0].type).toBe('REQUEST_UPDATE');
      expect(orderHandler.mock.calls[0][0].type).toBe('ORDER_UPDATE');
    });

    it('wraps non-JSON message body as RAW event', () => {
      const handler = vi.fn();
      const realtime = new RealtimeApi(createHttpClient('tok'));
      realtime.connect();

      const ws = getLastWs();
      ws.simulateSockJSOpen();
      ws.simulateStompConnected();

      realtime.onRequestUpdate(handler);

      const subFrame = ws.getAllSentFrames().find(f => f.startsWith('SUBSCRIBE'));
      const subId = subFrame?.match(/id:(sub-\d+)/)?.[1];

      // Send a non-JSON message
      const frame = `MESSAGE\nsubscription:${subId}\ndestination:/user/queue/requests\n\nplain text body\0`;
      ws.onmessage?.({ data: `a${JSON.stringify([frame])}` });

      expect(handler).toHaveBeenCalledOnce();
      expect(handler.mock.calls[0][0].type).toBe('RAW');
      expect(handler.mock.calls[0][0].message).toBe('plain text body');
    });
  });

  // ── Unsubscribe ─────────────────────────────────────────────────────

  describe('unsubscribe', () => {
    it('unsubscribe function sends STOMP UNSUBSCRIBE and stops message delivery', () => {
      const handler = vi.fn();
      const realtime = new RealtimeApi(createHttpClient('tok'));
      realtime.connect();

      const ws = getLastWs();
      ws.simulateSockJSOpen();
      ws.simulateStompConnected();

      const unsubscribe = realtime.onRequestUpdate(handler);

      // Get the subscription ID
      const subFrame = ws.getAllSentFrames().find(f => f.startsWith('SUBSCRIBE'));
      const subId = subFrame?.match(/id:(sub-\d+)/)?.[1];

      // Unsubscribe
      unsubscribe();

      // Should have sent UNSUBSCRIBE
      const unsubFrame = ws.getAllSentFrames().find(f => f.startsWith('UNSUBSCRIBE') && f.includes(subId!));
      expect(unsubFrame).toBeDefined();

      // Messages should no longer be delivered
      ws.simulateStompMessage(subId!, '/user/queue/requests', {
        type: 'REQUEST_UPDATE',
        message: 'Should not arrive',
        timestamp: '2024-01-01T00:00:00',
      });
      expect(handler).not.toHaveBeenCalled();
    });

    it('unsubscribe from pending subscription removes it before activation', () => {
      const handler = vi.fn();
      const realtime = new RealtimeApi(createHttpClient('tok'));

      // Subscribe before connect (queued)
      const unsubscribe = realtime.onRequestUpdate(handler);

      // Unsubscribe before connect
      unsubscribe();

      realtime.connect();
      const ws = getLastWs();
      ws.simulateSockJSOpen();
      ws.simulateStompConnected();

      // No SUBSCRIBE frame should have been sent for requests
      const subFrames = ws.getAllSentFrames().filter(f => f.startsWith('SUBSCRIBE') && f.includes('/user/queue/requests'));
      expect(subFrames).toHaveLength(0);
    });
  });

  // ── Disconnect ──────────────────────────────────────────────────────

  describe('disconnect()', () => {
    it('sends STOMP DISCONNECT and closes the WebSocket', () => {
      const realtime = new RealtimeApi(createHttpClient('tok'));
      realtime.connect();

      const ws = getLastWs();
      ws.simulateSockJSOpen();
      ws.simulateStompConnected();

      realtime.disconnect();

      const disconnectFrame = ws.getAllSentFrames().find(f => f.startsWith('DISCONNECT'));
      expect(disconnectFrame).toBeDefined();
      expect(ws.readyState).toBe(MockWebSocket.CLOSED);
    });

    it('clears all subscriptions on disconnect', () => {
      const handler = vi.fn();
      const realtime = new RealtimeApi(createHttpClient('tok'));
      realtime.connect();

      const ws = getLastWs();
      ws.simulateSockJSOpen();
      ws.simulateStompConnected();

      realtime.onRequestUpdate(handler);
      realtime.disconnect();

      expect(realtime.isConnected()).toBe(false);
    });

    it('can reconnect after disconnect', () => {
      const realtime = new RealtimeApi(createHttpClient('tok'));
      realtime.connect();

      const ws1 = getLastWs();
      ws1.simulateSockJSOpen();
      ws1.simulateStompConnected();

      realtime.disconnect();
      expect(MockWebSocket.instances).toHaveLength(1);

      realtime.connect();
      expect(MockWebSocket.instances).toHaveLength(2);

      const ws2 = getLastWs();
      ws2.simulateSockJSOpen();
      ws2.simulateStompConnected();

      expect(realtime.isConnected()).toBe(true);
    });
  });

  // ── SockJS frame handling ───────────────────────────────────────────

  describe('SockJS frame handling', () => {
    it('ignores heartbeat frames gracefully', () => {
      const realtime = new RealtimeApi(createHttpClient('tok'));
      realtime.connect();

      const ws = getLastWs();
      ws.simulateSockJSOpen();
      ws.simulateStompConnected();

      // Should not throw
      ws.simulateHeartbeat();
      expect(realtime.isConnected()).toBe(true);
    });

    it('handles empty/null data gracefully', () => {
      const realtime = new RealtimeApi(createHttpClient('tok'));
      realtime.connect();

      const ws = getLastWs();
      // Should not throw
      ws.onmessage?.({ data: '' });
      ws.onmessage?.({ data: null as any });
    });

    it('handles malformed SockJS message array gracefully', () => {
      const realtime = new RealtimeApi(createHttpClient('tok'));
      realtime.connect();

      const ws = getLastWs();
      // 'a' prefix with invalid JSON — should not throw
      ws.onmessage?.({ data: 'a{invalid json' });
    });
  });

  // ── URL construction ────────────────────────────────────────────────

  describe('URL construction', () => {
    it('converts http:// to ws:// in the WebSocket URL', () => {
      const realtime = new RealtimeApi(createHttpClient('tok'));
      realtime.connect();
      expect(getLastWs().url).toMatch(/^ws:\/\//);
    });

    it('converts https:// to wss:// in the WebSocket URL', () => {
      const http = new HttpClient({
        baseUrl: 'https://api.example.com',
        token: 'tok',
        fetch: createMockFetch({}),
      });
      const realtime = new RealtimeApi(http);
      realtime.connect();
      expect(getLastWs().url).toMatch(/^wss:\/\//);
    });

    it('encodes the token in the URL', () => {
      const http = new HttpClient({
        baseUrl: 'http://localhost:8080',
        token: 'token with spaces & special=chars',
        fetch: createMockFetch({}),
      });
      const realtime = new RealtimeApi(http);
      realtime.connect();
      expect(getLastWs().url).toContain('token=token%20with%20spaces%20%26%20special%3Dchars');
    });
  });
});