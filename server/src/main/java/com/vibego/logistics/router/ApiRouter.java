package com.vibego.logistics.router;

import com.vibego.logistics.handler.AuthHandler;
import com.vibego.logistics.handler.DriverHandler;
import com.vibego.logistics.handler.LocationHandler;
import com.vibego.logistics.handler.NotificationHandler;
import com.vibego.logistics.handler.OrderHandler;
import com.vibego.logistics.handler.RequestHandler;
import com.vibego.logistics.handler.UserHandler;
import com.vibego.logistics.handler.VehicleHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.path;

/**
 * Functional router configuration for the reactive API.
 * Replaces annotation-based @RestController with functional endpoints.
 */
@Configuration
@RequiredArgsConstructor
public class ApiRouter {

    private final AuthHandler authHandler;
    private final UserHandler userHandler;
    private final DriverHandler driverHandler;
    private final VehicleHandler vehicleHandler;
    private final OrderHandler orderHandler;
    private final RequestHandler requestHandler;
    private final LocationHandler locationHandler;
    private final NotificationHandler notificationHandler;

    @Bean
    @RouterOperations({
            // Auth endpoints
            @RouterOperation(
                    path = "/api/auth/register",
                    method = RequestMethod.POST,
                    beanClass = AuthHandler.class,
                    beanMethod = "register",
                    operation = @Operation(
                            operationId = "register",
                            summary = "Register a new user",
                            tags = {"Authentication"},
                            requestBody = @RequestBody(
                                    description = "Registration details",
                                    required = true,
                                    content = @Content(mediaType = "application/json")),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "User registered successfully"),
                                    @ApiResponse(responseCode = "400", description = "Invalid request data")
                            }
                    )
            ),
            @RouterOperation(
                    path = "/api/auth/login",
                    method = RequestMethod.POST,
                    beanClass = AuthHandler.class,
                    beanMethod = "login",
                    operation = @Operation(
                            operationId = "login",
                            summary = "Login and get JWT token",
                            tags = {"Authentication"},
                            requestBody = @RequestBody(
                                    description = "Login credentials with profile type",
                                    required = true,
                                    content = @Content(mediaType = "application/json")),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Login successful"),
                                    @ApiResponse(responseCode = "400", description = "Invalid credentials or missing profile type")
                            }
                    )
            ),
            @RouterOperation(
                    path = "/api/auth/profiles",
                    method = RequestMethod.POST,
                    beanClass = AuthHandler.class,
                    beanMethod = "addProfile",
                    operation = @Operation(
                            operationId = "addProfile",
                            summary = "Add a new profile to existing user",
                            tags = {"Authentication"},
                            security = @SecurityRequirement(name = "Bearer"),
                            requestBody = @RequestBody(
                                    description = "Profile details to add",
                                    required = true,
                                    content = @Content(mediaType = "application/json")),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Profile added successfully"),
                                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                                    @ApiResponse(responseCode = "400", description = "Invalid request data")
                            }
                    )
            ),
            // User endpoints
            @RouterOperation(
                    path = "/api/users/{id}",
                    method = RequestMethod.GET,
                    beanClass = UserHandler.class,
                    beanMethod = "getUser",
                    operation = @Operation(
                            operationId = "getUser",
                            summary = "Get user by ID",
                            tags = {"Users"},
                            security = @SecurityRequirement(name = "Bearer"),
                            parameters = @Parameter(name = "id", in = ParameterIn.PATH, required = true, description = "User ID"),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "User found"),
                                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                                    @ApiResponse(responseCode = "404", description = "User not found")
                            }
                    )
            ),
            @RouterOperation(
                    path = "/api/users",
                    method = RequestMethod.GET,
                    beanClass = UserHandler.class,
                    beanMethod = "getAllUsers",
                    operation = @Operation(
                            operationId = "getAllUsers",
                            summary = "Get all users",
                            tags = {"Users"},
                            security = @SecurityRequirement(name = "Bearer"),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "List of users"),
                                    @ApiResponse(responseCode = "401", description = "Unauthorized")
                            }
                    )
            ),
            @RouterOperation(
                    path = "/api/users/{id}",
                    method = RequestMethod.PUT,
                    beanClass = UserHandler.class,
                    beanMethod = "updateUser",
                    operation = @Operation(
                            operationId = "updateUser",
                            summary = "Update user by ID",
                            tags = {"Users"},
                            security = @SecurityRequirement(name = "Bearer"),
                            parameters = @Parameter(name = "id", in = ParameterIn.PATH, required = true, description = "User ID"),
                            requestBody = @RequestBody(description = "Updated user data", required = true),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "User updated"),
                                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                                    @ApiResponse(responseCode = "404", description = "User not found")
                            }
                    )
            ),
            @RouterOperation(
                    path = "/api/users/{id}",
                    method = RequestMethod.DELETE,
                    beanClass = UserHandler.class,
                    beanMethod = "deleteUser",
                    operation = @Operation(
                            operationId = "deleteUser",
                            summary = "Delete user by ID",
                            tags = {"Users"},
                            security = @SecurityRequirement(name = "Bearer"),
                            parameters = @Parameter(name = "id", in = ParameterIn.PATH, required = true, description = "User ID"),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "User deleted"),
                                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                                    @ApiResponse(responseCode = "404", description = "User not found")
                            }
                    )
            ),
            // Driver endpoints
            @RouterOperation(
                    path = "/api/drivers",
                    method = RequestMethod.POST,
                    beanClass = DriverHandler.class,
                    beanMethod = "createDriver",
                    operation = @Operation(
                            operationId = "createDriver",
                            summary = "Create a new driver",
                            tags = {"Drivers"},
                            security = @SecurityRequirement(name = "Bearer"),
                            requestBody = @RequestBody(description = "Driver details", required = true),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Driver created"),
                                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                                    @ApiResponse(responseCode = "400", description = "Invalid request data")
                            }
                    )
            ),
            @RouterOperation(
                    path = "/api/drivers/{id}",
                    method = RequestMethod.GET,
                    beanClass = DriverHandler.class,
                    beanMethod = "getDriver",
                    operation = @Operation(
                            operationId = "getDriver",
                            summary = "Get driver by ID",
                            tags = {"Drivers"},
                            security = @SecurityRequirement(name = "Bearer"),
                            parameters = @Parameter(name = "id", in = ParameterIn.PATH, required = true, description = "Driver ID"),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Driver found"),
                                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                                    @ApiResponse(responseCode = "404", description = "Driver not found")
                            }
                    )
            ),
            @RouterOperation(
                    path = "/api/drivers",
                    method = RequestMethod.GET,
                    beanClass = DriverHandler.class,
                    beanMethod = "getAllDrivers",
                    operation = @Operation(
                            operationId = "getAllDrivers",
                            summary = "Get all drivers",
                            tags = {"Drivers"},
                            security = @SecurityRequirement(name = "Bearer"),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "List of drivers"),
                                    @ApiResponse(responseCode = "401", description = "Unauthorized")
                            }
                    )
            ),
            // Vehicle endpoints
            @RouterOperation(
                    path = "/api/vehicles",
                    method = RequestMethod.POST,
                    beanClass = VehicleHandler.class,
                    beanMethod = "createVehicle",
                    operation = @Operation(
                            operationId = "createVehicle",
                            summary = "Create a new vehicle",
                            tags = {"Vehicles"},
                            security = @SecurityRequirement(name = "Bearer"),
                            requestBody = @RequestBody(description = "Vehicle details", required = true),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Vehicle created"),
                                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                                    @ApiResponse(responseCode = "400", description = "Invalid request data")
                            }
                    )
            ),
            @RouterOperation(
                    path = "/api/vehicles/{id}",
                    method = RequestMethod.GET,
                    beanClass = VehicleHandler.class,
                    beanMethod = "getVehicle",
                    operation = @Operation(
                            operationId = "getVehicle",
                            summary = "Get vehicle by ID",
                            tags = {"Vehicles"},
                            security = @SecurityRequirement(name = "Bearer"),
                            parameters = @Parameter(name = "id", in = ParameterIn.PATH, required = true, description = "Vehicle ID"),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Vehicle found"),
                                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                                    @ApiResponse(responseCode = "404", description = "Vehicle not found")
                            }
                    )
            ),
            @RouterOperation(
                    path = "/api/vehicles",
                    method = RequestMethod.GET,
                    beanClass = VehicleHandler.class,
                    beanMethod = "getAllVehicles",
                    operation = @Operation(
                            operationId = "getAllVehicles",
                            summary = "Get all vehicles",
                            tags = {"Vehicles"},
                            security = @SecurityRequirement(name = "Bearer"),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "List of vehicles"),
                                    @ApiResponse(responseCode = "401", description = "Unauthorized")
                            }
                    )
            ),
            // Order endpoints
            @RouterOperation(
                    path = "/api/orders",
                    method = RequestMethod.POST,
                    beanClass = OrderHandler.class,
                    beanMethod = "createOrder",
                    operation = @Operation(
                            operationId = "createOrder",
                            summary = "Create a new order",
                            tags = {"Orders"},
                            security = @SecurityRequirement(name = "Bearer"),
                            requestBody = @RequestBody(description = "Order details", required = true),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Order created"),
                                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                                    @ApiResponse(responseCode = "400", description = "Invalid request data")
                            }
                    )
            ),
            @RouterOperation(
                    path = "/api/orders/{id}",
                    method = RequestMethod.GET,
                    beanClass = OrderHandler.class,
                    beanMethod = "getOrder",
                    operation = @Operation(
                            operationId = "getOrder",
                            summary = "Get order by ID",
                            tags = {"Orders"},
                            security = @SecurityRequirement(name = "Bearer"),
                            parameters = @Parameter(name = "id", in = ParameterIn.PATH, required = true, description = "Order ID"),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Order found"),
                                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                                    @ApiResponse(responseCode = "404", description = "Order not found")
                            }
                    )
            ),
            @RouterOperation(
                    path = "/api/orders/{id}/cancel",
                    method = RequestMethod.POST,
                    beanClass = OrderHandler.class,
                    beanMethod = "cancelOrder",
                    operation = @Operation(
                            operationId = "cancelOrder",
                            summary = "Cancel an order",
                            tags = {"Orders"},
                            security = @SecurityRequirement(name = "Bearer"),
                            parameters = @Parameter(name = "id", in = ParameterIn.PATH, required = true, description = "Order ID"),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Order cancelled"),
                                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                                    @ApiResponse(responseCode = "404", description = "Order not found")
                            }
                    )
            ),
            @RouterOperation(
                    path = "/api/orders/{id}/status",
                    method = RequestMethod.POST,
                    beanClass = OrderHandler.class,
                    beanMethod = "updateOrderStatus",
                    operation = @Operation(
                            operationId = "updateOrderStatus",
                            summary = "Update order status",
                            tags = {"Orders"},
                            security = @SecurityRequirement(name = "Bearer"),
                            parameters = @Parameter(name = "id", in = ParameterIn.PATH, required = true, description = "Order ID"),
                            requestBody = @RequestBody(description = "New status", required = true),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Status updated"),
                                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                                    @ApiResponse(responseCode = "404", description = "Order not found")
                            }
                    )
            ),
            @RouterOperation(
                    path = "/api/orders/driver/{driverId}",
                    method = RequestMethod.GET,
                    beanClass = OrderHandler.class,
                    beanMethod = "getDriverOrders",
                    operation = @Operation(
                            operationId = "getDriverOrders",
                            summary = "Get orders for a driver",
                            tags = {"Orders"},
                            security = @SecurityRequirement(name = "Bearer"),
                            parameters = @Parameter(name = "driverId", in = ParameterIn.PATH, required = true, description = "Driver ID"),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "List of orders"),
                                    @ApiResponse(responseCode = "401", description = "Unauthorized")
                            }
                    )
            ),
            // Request endpoints
            @RouterOperation(
                    path = "/api/requests",
                    method = RequestMethod.POST,
                    beanClass = RequestHandler.class,
                    beanMethod = "createRequest",
                    operation = @Operation(
                            operationId = "createRequest",
                            summary = "Create a new request",
                            tags = {"Requests"},
                            security = @SecurityRequirement(name = "Bearer"),
                            requestBody = @RequestBody(description = "Request details", required = true),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Request created"),
                                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                                    @ApiResponse(responseCode = "400", description = "Invalid request data")
                            }
                    )
            ),
            @RouterOperation(
                    path = "/api/requests/{id}/status",
                    method = RequestMethod.GET,
                    beanClass = RequestHandler.class,
                    beanMethod = "getRequestStatus",
                    operation = @Operation(
                            operationId = "getRequestStatus",
                            summary = "Get request status",
                            tags = {"Requests"},
                            security = @SecurityRequirement(name = "Bearer"),
                            parameters = @Parameter(name = "id", in = ParameterIn.PATH, required = true, description = "Request ID"),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Request status"),
                                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                                    @ApiResponse(responseCode = "404", description = "Request not found")
                            }
                    )
            ),
            @RouterOperation(
                    path = "/api/requests/{id}/status",
                    method = RequestMethod.PATCH,
                    beanClass = RequestHandler.class,
                    beanMethod = "updateStatus",
                    operation = @Operation(
                            operationId = "updateRequestStatus",
                            summary = "Update request status",
                            tags = {"Requests"},
                            security = @SecurityRequirement(name = "Bearer"),
                            parameters = @Parameter(name = "id", in = ParameterIn.PATH, required = true, description = "Request ID"),
                            requestBody = @RequestBody(description = "New status", required = true),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Status updated"),
                                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                                    @ApiResponse(responseCode = "404", description = "Request not found")
                            }
                    )
            ),
            @RouterOperation(
                    path = "/api/requests",
                    method = RequestMethod.GET,
                    beanClass = RequestHandler.class,
                    beanMethod = "getAllRequests",
                    operation = @Operation(
                            operationId = "getAllRequests",
                            summary = "Get all requests",
                            tags = {"Requests"},
                            security = @SecurityRequirement(name = "Bearer"),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "List of requests"),
                                    @ApiResponse(responseCode = "401", description = "Unauthorized")
                            }
                    )
            ),
            // Location endpoints
            @RouterOperation(
                    path = "/api/locations",
                    method = RequestMethod.POST,
                    beanClass = LocationHandler.class,
                    beanMethod = "recordLocation",
                    operation = @Operation(
                            operationId = "recordLocation",
                            summary = "Record a location update",
                            tags = {"Locations"},
                            security = @SecurityRequirement(name = "Bearer"),
                            requestBody = @RequestBody(description = "Location data", required = true),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Location recorded"),
                                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                                    @ApiResponse(responseCode = "400", description = "Invalid request data")
                            }
                    )
            ),
            @RouterOperation(
                    path = "/api/locations/users/{userId}/latest",
                    method = RequestMethod.GET,
                    beanClass = LocationHandler.class,
                    beanMethod = "getLatestUserLocation",
                    operation = @Operation(
                            operationId = "getLatestUserLocation",
                            summary = "Get latest location for a user",
                            tags = {"Locations"},
                            security = @SecurityRequirement(name = "Bearer"),
                            parameters = @Parameter(name = "userId", in = ParameterIn.PATH, required = true, description = "User ID"),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Latest location"),
                                    @ApiResponse(responseCode = "401", description = "Unauthorized")
                            }
                    )
            ),
            @RouterOperation(
                    path = "/api/locations/users/{userId}/history",
                    method = RequestMethod.GET,
                    beanClass = LocationHandler.class,
                    beanMethod = "getUserLocationHistory",
                    operation = @Operation(
                            operationId = "getUserLocationHistory",
                            summary = "Get location history for a user",
                            tags = {"Locations"},
                            security = @SecurityRequirement(name = "Bearer"),
                            parameters = @Parameter(name = "userId", in = ParameterIn.PATH, required = true, description = "User ID"),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Location history"),
                                    @ApiResponse(responseCode = "401", description = "Unauthorized")
                            }
                    )
            ),
            @RouterOperation(
                    path = "/api/locations/drivers/{driverId}/latest",
                    method = RequestMethod.GET,
                    beanClass = LocationHandler.class,
                    beanMethod = "getLatestDriverLocation",
                    operation = @Operation(
                            operationId = "getLatestDriverLocation",
                            summary = "Get latest location for a driver",
                            tags = {"Locations"},
                            security = @SecurityRequirement(name = "Bearer"),
                            parameters = @Parameter(name = "driverId", in = ParameterIn.PATH, required = true, description = "Driver ID"),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Latest location"),
                                    @ApiResponse(responseCode = "401", description = "Unauthorized")
                            }
                    )
            ),
            @RouterOperation(
                    path = "/api/locations/drivers/{driverId}/history",
                    method = RequestMethod.GET,
                    beanClass = LocationHandler.class,
                    beanMethod = "getDriverLocationHistory",
                    operation = @Operation(
                            operationId = "getDriverLocationHistory",
                            summary = "Get location history for a driver",
                            tags = {"Locations"},
                            security = @SecurityRequirement(name = "Bearer"),
                            parameters = @Parameter(name = "driverId", in = ParameterIn.PATH, required = true, description = "Driver ID"),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Location history"),
                                    @ApiResponse(responseCode = "401", description = "Unauthorized")
                            }
                    )
            ),
            // Notification endpoints
            @RouterOperation(
                    path = "/api/notifications/driver/{driverId}",
                    method = RequestMethod.GET,
                    beanClass = NotificationHandler.class,
                    beanMethod = "getNotifications",
                    operation = @Operation(
                            operationId = "getNotifications",
                            summary = "Get notifications for a driver",
                            tags = {"Notifications"},
                            security = @SecurityRequirement(name = "Bearer"),
                            parameters = @Parameter(name = "driverId", in = ParameterIn.PATH, required = true, description = "Driver ID"),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "List of notifications"),
                                    @ApiResponse(responseCode = "401", description = "Unauthorized")
                            }
                    )
            ),
            @RouterOperation(
                    path = "/api/notifications/{id}/respond",
                    method = RequestMethod.POST,
                    beanClass = NotificationHandler.class,
                    beanMethod = "respondToNotification",
                    operation = @Operation(
                            operationId = "respondToNotification",
                            summary = "Respond to a notification",
                            tags = {"Notifications"},
                            security = @SecurityRequirement(name = "Bearer"),
                            parameters = @Parameter(name = "id", in = ParameterIn.PATH, required = true, description = "Notification ID"),
                            requestBody = @RequestBody(description = "Response data", required = true),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Response recorded"),
                                    @ApiResponse(responseCode = "401", description = "Unauthorized"),
                                    @ApiResponse(responseCode = "404", description = "Notification not found")
                            }
                    )
            )
    })
    public RouterFunction<ServerResponse> routes() {
        return RouterFunctions.nest(path("/api"),
                RouterFunctions.nest(path("/auth"),
                        RouterFunctions.route()
                                .POST("/register", authHandler::register)
                                .POST("/login", authHandler::login)
                                .POST("/profiles", authHandler::addProfile)
                                .build())
                        .andNest(path("/users"),
                                RouterFunctions.route()
                                        .GET("/{id}", userHandler::getUser)
                                        .GET("", userHandler::getAllUsers)
                                        .PUT("/{id}", userHandler::updateUser)
                                        .DELETE("/{id}", userHandler::deleteUser)
                                        .build())
                        .andNest(path("/drivers"),
                                RouterFunctions.route()
                                        .POST("", driverHandler::createDriver)
                                        .GET("/{id}", driverHandler::getDriver)
                                        .GET("", driverHandler::getAllDrivers)
                                        .build())
                        .andNest(path("/vehicles"),
                                RouterFunctions.route()
                                        .POST("", vehicleHandler::createVehicle)
                                        .GET("/{id}", vehicleHandler::getVehicle)
                                        .GET("", vehicleHandler::getAllVehicles)
                                        .build())
                        .andNest(path("/orders"),
                                RouterFunctions.route()
                                        .POST("", orderHandler::createOrder)
                                        .GET("/{id}", orderHandler::getOrder)
                                        .POST("/{id}/cancel", orderHandler::cancelOrder)
                                        .POST("/{id}/status", orderHandler::updateOrderStatus)
                                        .GET("/driver/{driverId}", orderHandler::getDriverOrders)
                                        .build())
                        .andNest(path("/requests"),
                                RouterFunctions.route()
                                        .POST("", requestHandler::createRequest)
                                        .GET("/{id}/status", requestHandler::getRequestStatus)
                                        .PATCH("/{id}/status", requestHandler::updateStatus)
                                        .GET("", requestHandler::getAllRequests)
                                        .build())
                        .andNest(path("/locations"),
                                RouterFunctions.route()
                                        .POST("", locationHandler::recordLocation)
                                        .GET("/users/{userId}/latest", locationHandler::getLatestUserLocation)
                                        .GET("/users/{userId}/history", locationHandler::getUserLocationHistory)
                                        .GET("/drivers/{driverId}/latest", locationHandler::getLatestDriverLocation)
                                        .GET("/drivers/{driverId}/history", locationHandler::getDriverLocationHistory)
                                        .build())
                        .andNest(path("/notifications"),
                                RouterFunctions.route()
                                        .GET("/driver/{driverId}", notificationHandler::getNotifications)
                                        .POST("/{id}/respond", notificationHandler::respondToNotification)
                                        .build()));
    }
}