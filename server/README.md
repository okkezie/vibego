# Vibego Logistics Backend

A reactive Spring Boot backend for a logistics platform managing drivers, vehicles, requests, notifications, orders, and real-time location tracking.

## Technology Stack

- **Java 25** - Latest LTS Java version
- **Spring Boot 4.0.2** - Latest Spring Boot framework
- **Spring WebFlux** - Reactive, non-blocking web framework
- **Spring Data MongoDB Reactive** - Reactive MongoDB integration
- **Spring Security** - JWT-based authentication with reactive support
- **MongoDB** - NoSQL database for scalable data storage
- **JWT (jjwt 0.12.6)** - Secure token-based authentication
- **Lombok** - Boilerplate code reduction
- **springdoc-openapi 3.0.2** - OpenAPI/Swagger UI documentation
- **Logback** - Async non-blocking logging

## Architecture

The application follows a **reactive functional endpoint** pattern using Spring WebFlux:

- **Functional Routing** (`RouterFunction`) instead of annotation-based controllers
- **Non-blocking I/O** throughout the stack (WebFlux + Reactive MongoDB)
- **Event-driven** async processing for notifications and order lifecycle
- ~~WebSocket support for real-time updates via STOMP~~ (temporarily disabled)

## Key Features

### User Management
- Multi-profile user accounts (Customer, Driver, Admin)
- JWT authentication with profile-type switching
- Role-based permissions per profile type
- Soft-delete support with audit trail

### Request & Order Lifecycle
- Create package delivery requests with detailed specifications
- Async driver notification and matching
- Real-time status updates via WebSocket
- Order cancellation with cascading updates

### Driver Operations
- Driver profile management with license/identity tracking
- Vehicle assignment and status tracking
- Push notifications for new delivery requests
- Accept/decline workflow with automatic matching

### Location Tracking
- Real-time location updates for users and drivers
- Location history with timestamps
- Automatic user location synchronization

### Real-Time Notifications
- WebSocket-based push notifications via STOMP (currently disabled - see note below)
- User-specific message queues
- Topic-based broadcasting for request/order updates

## WebSocket Status

**Note:** WebSocket functionality has been temporarily disabled due to the migration to Spring Boot 4.0.2 with WebFlux. The previous STOMP-based WebSocket implementation required servlet support which conflicts with the reactive WebFlux architecture.

To re-enable WebSocket functionality, the application needs to be updated to use reactive WebSocket handlers instead of STOMP. All WebSocket notification calls currently log to the console instead of sending actual WebSocket messages.

## API Endpoints

### Authentication (`/api/auth`)
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/register` | Register a new user | No |
| POST | `/login` | Login with profile type selection | No |
| POST | `/profiles` | Add a new profile to existing user | Yes |

### Users (`/api/users`)
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/` | Get all users | Yes |
| GET | `/{id}` | Get user by ID | Yes |
| PUT | `/{id}` | Update user | Yes |
| DELETE | `/{id}` | Soft delete user | Yes |

### Drivers (`/api/drivers`)
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/` | Get all drivers | Yes |
| GET | `/{id}` | Get driver by ID | Yes |
| POST | `/` | Create new driver | Yes |

### Vehicles (`/api/vehicles`)
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/` | Get all vehicles | Yes |
| GET | `/{id}` | Get vehicle by ID | Yes |
| POST | `/` | Create new vehicle | Yes |

### Requests (`/api/requests`)
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/` | Get all requests | Yes |
| POST | `/` | Create new delivery request | Yes |
| GET | `/{id}/status` | Get request status | Yes |
| PATCH | `/{id}/status` | Update request status | Yes |

### Orders (`/api/orders`)
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/` | Create new order | Yes |
| GET | `/{id}` | Get order by ID | Yes |
| POST | `/{id}/cancel` | Cancel an order | Yes |
| POST | `/{id}/status` | Update order status | Yes |
| GET | `/driver/{driverId}` | Get orders for driver | Yes |

### Locations (`/api/locations`)
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/` | Record location update | Yes |
| GET | `/users/{userId}/latest` | Get latest user location | Yes |
| GET | `/users/{userId}/history` | Get user location history | Yes |
| GET | `/drivers/{driverId}/latest` | Get latest driver location | Yes |
| GET | `/drivers/{driverId}/history` | Get driver location history | Yes |

### Notifications (`/api/notifications`)
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/driver/{driverId}` | Get driver notifications | Yes |
| POST | `/{id}/respond` | Respond to notification | Yes |

## WebSocket Destinations (Currently Disabled)

**Note:** WebSocket functionality has been temporarily disabled. The destinations below show the planned structure for when WebSocket is re-implemented using reactive WebSocket handlers.

### User-Specific Queues
- `/user/{username}/queue/requests` - Request lifecycle updates
- `/user/{username}/queue/orders` - Order lifecycle updates
- `/user/{username}/queue/notifications` - Driver notification alerts
- `/user/{username}/queue/locations` - Location updates

### Broadcast Topics
- `/topic/requests/{requestId}` - Request-specific updates
- `/topic/orders/{orderId}` - Order-specific updates
- `/topic/driver/requests` - New request broadcasts to drivers

## Logging

The application uses **async non-blocking logging** with Logback:

- **Async Appenders** with `neverBlock=true` for non-blocking operation
- **Request/Response Logging** via `ReactiveLoggingFilter`
- **Structured Logging** with request IDs for traceability
- **Service Operation Logging** throughout all handlers and services

### Log Configuration
- Console output with async appender (1024 message queue)
- File output with daily rolling policy (30-day retention, 1GB max)
- Separate log levels per package (`com.vibego.logistics=DEBUG`)

## Running the Application

### Prerequisites
- Java 25 JDK
- Maven 3.9+
- MongoDB (or use embedded MongoDB for development)

### Development Mode
```bash
mvn spring-boot:run
```

### Build JAR
```bash
mvn clean package
java -jar target/vibego-logistics-0.0.1-SNAPSHOT.jar
```

### Docker
```bash
docker build -t vibego-logistics .
docker run -p 8080:8080 vibego-logistics
```

## API Documentation

Access Swagger UI at: `http://localhost:8080/swagger-ui.html`

OpenAPI spec available at: `http://localhost:8080/v3/api-docs`

## Configuration

Key configuration in `application.yml`:

```yaml
spring:
  data:
    mongodb:
      uri: mongodb://localhost:27017/vibego
      
server:
  port: 8080

logging:
  level:
    com.vibego.logistics: DEBUG
```

## Data Models

### Core Entities
- **User** - Multi-profile user accounts
- **DriverProfile** - Driver-specific data (license, identity, status)
- **CustomerProfile** - Customer preferences and addresses
- **AdminProfile** - Admin role configuration
- **Vehicle** - Vehicle information and status
- **Request** - Delivery request with package details
- **Order** - Assigned delivery order
- **Notification** - Driver notifications
- **LocationRecord** - GPS tracking data

## Security

- JWT tokens with configurable expiration
- Profile-type based authorization
- Password hashing with BCrypt
- Protected endpoints require Bearer token in Authorization header

## Testing

```bash
mvn test
```

Tests use embedded MongoDB (Flapdoodle) for isolation.
