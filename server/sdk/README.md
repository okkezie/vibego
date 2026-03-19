# @vibego/logistics-sdk

TypeScript SDK for the **VibeGo Logistics API**. Works with any JavaScript-based frontend framework (React, Vue, Angular, Svelte, Next.js, Nuxt, etc.) or plain JavaScript/TypeScript.

## Features

- 🔐 **User Authentication** — register & login for all roles (customer, driver, admin) with automatic JWT token management
- 📦 **Package Delivery Requests** — create delivery requests, track status, list all requests
- 🚚 **Order Management** — get order details, cancel orders, list driver orders
- 👤 **Driver Management** — create driver profiles, get details, list drivers
- 🔔 **Driver Notifications** — retrieve pending delivery requests, accept or decline assignments
- 🚗 **Vehicle Management** — register vehicles, get details, list fleet
- 🧹 **HATEOAS Unwrapping** — automatically strips Spring HATEOAS `_links` so you get clean objects
- 🌐 **Universal** — uses the `fetch` API (browsers, Node 18+, Deno, Bun); bring your own `fetch` for older runtimes

## Installation

```bash
# From the project root
cd sdk
npm install

# Build the SDK
npm run build
```

To use in another project:

```bash
# Install from local path
npm install ../path/to/sdk

# Or link for development
cd sdk && npm link
cd ../my-frontend && npm link @vibego/logistics-sdk
```

## Quick Start

```typescript
import { createVibeGoClient, RequestStatus } from '@vibego/logistics-sdk';

// 1. Create the client
const client = createVibeGoClient({
  baseUrl: 'http://localhost:8080',
});

// 2. Register a new user
const user = await client.auth.register({
  username: 'john_doe',
  password: 'securePassword123',
  email: 'john@example.com',
  role: 'USER', // "USER", "DRIVER", or "ADMIN"
});

// 3. Login (JWT token is stored automatically)
const { token, username } = await client.auth.login({
  username: 'john_doe',
  password: 'securePassword123',
});
// All subsequent API calls are now authenticated!

// 4. Create a delivery request
const request = await client.requests.create({
  userId: 'john_doe',
  packageType: 'electronics',
  weight: 2.5,
  fragility: true,
  description: 'Laptop — handle with care',
  urgency: 'high',
  category: 'fragile',
  pickupLocation: '123 Main Street, New York',
  deliveryLocation: '456 Oak Avenue, Brooklyn',
});

console.log(`Request created: #${request.id} — ${request.status}`);
```

## API Reference

### Authentication (`client.auth`)

```typescript
// Register a new user (customer, driver, or admin)
const user = await client.auth.register({
  username: 'jane',
  password: 'pass123',
  email: 'jane@example.com',
  role: 'DRIVER',
});

// Login — token is auto-stored for subsequent requests
const { token } = await client.auth.login({
  username: 'jane',
  password: 'pass123',
});

// Check if authenticated
client.auth.isAuthenticated(); // true

// Manually set a token (e.g. from localStorage)
client.auth.setToken('eyJhbGciOi...');

// Get the current token
const currentToken = client.auth.getToken();

// Logout (clears the stored token)
client.auth.logout();
```

### Delivery Requests (`client.requests`)

```typescript
// Create a new delivery request
const request = await client.requests.create({
  userId: 'john_doe',
  packageType: 'documents',
  weight: 0.5,
  urgency: 'medium',
  category: 'standard',
  pickupLocation: '100 Broadway',
  deliveryLocation: '200 5th Ave',
  callbackUrl: 'https://myapp.com/webhook', // optional
});

// Get request status and details
const status = await client.requests.getStatus(request.id);
console.log(status.status); // "PENDING" | "PROCESSING" | "DRIVERS_NOTIFIED" | ...

// Update request status (e.g. by a driver)
import { RequestStatus } from '@vibego/logistics-sdk';
const updated = await client.requests.updateStatus(request.id, RequestStatus.IN_TRANSIT);

// List all requests
const allRequests = await client.requests.list();
```

### Orders (`client.orders`)

```typescript
// Get order details
const order = await client.orders.get(orderId);
console.log(order.status); // "PENDING" | "ACCEPTED" | "IN_PROGRESS" | "COMPLETED" | ...

// Get all orders for a specific driver
const driverOrders = await client.orders.getByDriver(driverId);

// Cancel an order
const cancelled = await client.orders.cancel(orderId);

// Create an order (typically done by the system, but available for admin use)
const newOrder = await client.orders.create({
  requestId: 1,
  vehicleId: 5,
  driverId: 3,
});
```

### Driver Notifications (`client.notifications`)

This is the primary interface for drivers to view and respond to delivery assignments.

```typescript
// Get pending delivery request notifications for a driver
const pending = await client.notifications.getPending(driverId);

for (const notification of pending) {
  console.log(`Request #${notification.requestId}: ${notification.message}`);
}

// Accept a delivery request
const accepted = await client.notifications.respond(notificationId, {
  accept: true,
  driverId: 3,
});

// Decline a delivery request
const declined = await client.notifications.respond(notificationId, {
  accept: false,
  driverId: 3,
});
```

### Drivers (`client.drivers`)

```typescript
// Create a driver profile
const driver = await client.drivers.create({
  name: 'Jane Smith',
  identityNumber: 'DL-987654',
  phone: '+1-555-0100',
  email: 'jane@drivers.com',
  gender: 'Female',
  addressCity: 'New York',
  addressState: 'NY',
});

// Get driver details
const details = await client.drivers.get(driver.id);

// List all drivers
const allDrivers = await client.drivers.list();
```

### Vehicles (`client.vehicles`)

```typescript
// Register a new vehicle
const vehicle = await client.vehicles.create({
  name: 'Delivery Van #7',
  capacity: 500,
  make: 'Ford',
  model: 'Transit',
  year: 2023,
  type: 'VAN', // "BIKE", "VAN", or "TRUCK"
});

// Get vehicle details
const details = await client.vehicles.get(vehicle.id);

// List all vehicles
const fleet = await client.vehicles.list();
```

## Error Handling

All API errors throw a `VibeGoError` with structured details:

```typescript
import { VibeGoError } from '@vibego/logistics-sdk';

try {
  await client.auth.login({ username: 'wrong', password: 'wrong' });
} catch (error) {
  if (error instanceof VibeGoError) {
    console.error(`API Error ${error.status}: ${error.statusText}`);
    console.error('URL:', error.url);
    console.error('Response body:', error.body);
  }
}
```

## Token Persistence

The SDK stores the JWT token in memory. For persistence across page reloads, save the token to `localStorage` and restore it:

```typescript
// After login
const { token } = await client.auth.login({ username: 'john', password: 'pass' });
localStorage.setItem('vibego_token', token);

// On app startup
const savedToken = localStorage.getItem('vibego_token');
if (savedToken) {
  client.auth.setToken(savedToken);
}
```

## Framework Examples

### React

```tsx
import { createVibeGoClient } from '@vibego/logistics-sdk';
import { useState, useEffect } from 'react';

const client = createVibeGoClient({ baseUrl: 'http://localhost:8080' });

function App() {
  const [requests, setRequests] = useState([]);

  useEffect(() => {
    client.requests.list().then(setRequests);
  }, []);

  return (
    <ul>
      {requests.map((req) => (
        <li key={req.id}>{req.packageType} — {req.status}</li>
      ))}
    </ul>
  );
}
```

### Vue 3

```vue
<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { createVibeGoClient, type DeliveryRequest } from '@vibego/logistics-sdk';

const client = createVibeGoClient({ baseUrl: 'http://localhost:8080' });
const requests = ref<DeliveryRequest[]>([]);

onMounted(async () => {
  requests.value = await client.requests.list();
});
</script>
```

### Plain JavaScript

```html
<script type="module">
  import { createVibeGoClient } from './node_modules/@vibego/logistics-sdk/dist/index.mjs';

  const client = createVibeGoClient({ baseUrl: 'http://localhost:8080' });

  const { token } = await client.auth.login({ username: 'john', password: 'pass' });
  const request = await client.requests.create({
    userId: 'john',
    packageType: 'documents',
    weight: 1,
    urgency: 'low',
    category: 'standard',
    pickupLocation: 'A',
    deliveryLocation: 'B',
  });
  console.log('Created request:', request);
</script>
```

### Custom Fetch (Node.js < 18)

```typescript
import fetch from 'node-fetch';
import { createVibeGoClient } from '@vibego/logistics-sdk';

const client = createVibeGoClient({
  baseUrl: 'http://localhost:8080',
  fetch: fetch as any,
});
```

## Enums

The SDK exports all backend enums for type-safe status comparisons:

```typescript
import {
  RequestStatus,   // PENDING, PROCESSING, DRIVERS_NOTIFIED, DRIVER_ACCEPTED, ORDER_CREATED, IN_TRANSIT, DELIVERED, CANCELLED, FAILED
  OrderStatus,     // PENDING, ACCEPTED, IN_PROGRESS, COMPLETED, CANCELLED, FAILED
  NotificationStatus, // PENDING, ACCEPTED, DECLINED, EXPIRED
  DriverStatus,    // AVAILABLE, BUSY, OFFLINE, VERIFIED, SUSPENDED
  VehicleStatus,   // AVAILABLE, IN_USE, MAINTENANCE, OUT_OF_SERVICE
} from '@vibego/logistics-sdk';
```

## TypeScript Support

The SDK is written in TypeScript and ships with full type declarations. All interfaces and enums are exported for use in your application:

```typescript
import type {
  User,
  DeliveryRequest,
  Order,
  Driver,
  Vehicle,
  Notification,
  CreateRequestPayload,
  CreateOrderPayload,
  VibeGoConfig,
} from '@vibego/logistics-sdk';
```

## License

MIT