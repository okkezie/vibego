# VibeGo Logistics — Demo Frontend

A minimal single-page demo app that exercises the `@vibego/logistics-sdk` against
the VibeGo Logistics backend. No build step required — just open in a browser.

## Prerequisites

1. **Backend running** at `http://localhost:8080` (the Spring Boot app).
2. **SDK built** — from the repo root run:
   ```bash
   cd sdk && npm install && npm run build
   ```

## Running the Demo

The demo ships with its own zero-dependency Node.js server:

```bash
# From the project root
cd demo
npm start          # starts on http://localhost:3000

# Or with a custom port
PORT=4000 npm start
```

Then open **http://localhost:3000** in your browser.

> The server maps `/sdk/*` to the built SDK bundle at `sdk/dist/`, so no
> symlinks or `npm link` are needed.

## What the Demo Covers

| Feature | Where in the UI |
|---|---|
| **User registration** (Customer or Driver) | Auth screen → Register tab |
| **User login** (JWT auto-stored) | Auth screen → Login tab |
| **Create delivery request** | Customer mode → "New Delivery Request" form |
| **View my requests + status** | Customer mode → "My Requests" table (+ Refresh) |
| **Lookup request by ID** | Customer mode → "Lookup Request Status" |
| **View pending driver notifications** | Driver mode → "Pending Requests" table |
| **Accept / Decline a request** | Driver mode → ✓ Accept / ✗ Decline buttons |
| **View driver orders** | Driver mode → "My Orders" table |
| **Cancel an order** | Driver mode → Cancel button on active orders |
| **Lookup order by ID** | Driver mode → "Lookup Order Details" |
| **Activity log** | Bottom panel — shows every SDK call and result |

## Testing Flow

A typical end-to-end test:

1. **Register** a customer account (role: Customer)
2. **Login** with the customer
3. **Create a delivery request** (fill in the form, submit)
4. **Switch to Driver mode** → set the driver ID → refresh pending notifications
5. **Accept** the notification → order is created
6. **Check "My Orders"** to see the new order
7. Switch back to **Customer mode** → **Refresh** requests → see status updated
