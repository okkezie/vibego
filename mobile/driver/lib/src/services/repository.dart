import '../models/api_response.dart';
import '../models/auth_models.dart';
import '../models/driver_model.dart';
import '../models/location_model.dart';
import '../models/notification_model.dart';
import '../models/order_model.dart';
import '../models/request_model.dart';
import '../models/user_model.dart';
import '../models/vehicle_model.dart';
import 'api_client.dart';
import 'auth_service.dart';
import 'driver_service.dart';
import 'location_service.dart';
import 'notification_service.dart';
import 'order_service.dart';
import 'request_service.dart';
import 'user_service.dart';
import 'vehicle_service.dart';

class Repository {
  Repository(ApiClient apiClient)
      : auth = AuthService(apiClient),
        users = UserService(apiClient),
        requests = RequestService(apiClient),
        orders = OrderService(apiClient),
        notifications = NotificationService(apiClient),
        drivers = DriverService(apiClient),
        vehicles = VehicleService(apiClient),
        locations = LocationService(apiClient);

  final AuthService auth;
  final UserService users;
  final RequestService requests;
  final OrderService orders;
  final NotificationService notifications;
  final DriverService drivers;
  final VehicleService vehicles;
  final LocationService locations;

  Future<ApiResponse<AuthResponse>> login(LoginRequest request) => auth.login(request);
  Future<ApiResponse<AuthResponse>> register(RegisterRequest request) => auth.register(request);
  Future<ApiResponse<List<UserModel>>> fetchUsers() => users.fetchUsers();
  Future<ApiResponse<UserModel>> fetchUser(int id) => users.fetchUser(id);
  Future<ApiResponse<RequestModel>> createRequest(RequestModel request) => requests.createRequest(request);
  Future<ApiResponse<List<RequestModel>>> fetchRequests() => requests.fetchRequests();
  Future<ApiResponse<RequestModel>> fetchRequestStatus(int id) => requests.fetchRequestStatus(id);
  Future<ApiResponse<RequestModel>> updateRequestStatus(int id, String status) => requests.updateRequestStatus(id, status);
  Future<ApiResponse<OrderModel>> createOrder(OrderModel order) => orders.createOrder(order);
  Future<ApiResponse<OrderModel>> fetchOrder(int id) => orders.fetchOrder(id);
  Future<ApiResponse<OrderModel>> cancelOrder(int id) => orders.cancelOrder(id);
  Future<ApiResponse<OrderModel>> updateOrderStatus(int id, String status) => orders.updateOrderStatus(id, status);
  Future<ApiResponse<List<OrderModel>>> fetchDriverOrders(int driverId) => orders.fetchDriverOrders(driverId);
  Future<ApiResponse<List<NotificationModel>>> fetchDriverNotifications(int driverId) => notifications.fetchDriverNotifications(driverId);
  Future<ApiResponse<NotificationModel>> respondToNotification(int id, bool accept, int driverId) =>
      notifications.respondToNotification(id, accept, driverId);
  Future<ApiResponse<List<DriverModel>>> fetchDrivers() => drivers.fetchDrivers();
  Future<ApiResponse<DriverModel>> fetchDriver(int id) => drivers.fetchDriver(id);
  Future<ApiResponse<List<VehicleModel>>> fetchVehicles() => vehicles.fetchVehicles();
  Future<ApiResponse<VehicleModel>> fetchVehicle(int id) => vehicles.fetchVehicle(id);
  Future<ApiResponse<LocationModel>> recordLocation(LocationModel location) => locations.recordLocation(location);
  Future<ApiResponse<LocationModel>> fetchLatestUserLocation(int userId) => locations.fetchLatestUserLocation(userId);
  Future<ApiResponse<LocationModel>> fetchLatestDriverLocation(int driverId) => locations.fetchLatestDriverLocation(driverId);
  Future<ApiResponse<List<LocationModel>>> fetchUserLocationHistory(int userId) => locations.fetchUserLocationHistory(userId);
  Future<ApiResponse<List<LocationModel>>> fetchDriverLocationHistory(int driverId) => locations.fetchDriverLocationHistory(driverId);
}
