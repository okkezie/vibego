import '../models/api_response.dart';
import '../models/order_model.dart';
import 'api_client.dart';

class OrderService {
  OrderService(this.apiClient);

  final ApiClient apiClient;

  Future<ApiResponse<OrderModel>> createOrder(OrderModel order) async {
    final json = await apiClient.post('/orders', order.toJson());
    return ApiResponse.fromJson(json, (data) => OrderModel.fromJson(data as Map<String, dynamic>));
  }

  Future<ApiResponse<OrderModel>> fetchOrder(int id) async {
    final json = await apiClient.get('/orders/$id');
    return ApiResponse.fromJson(json, (data) => OrderModel.fromJson(data as Map<String, dynamic>));
  }

  Future<ApiResponse<OrderModel>> cancelOrder(int id) async {
    final json = await apiClient.post('/orders/$id/cancel', {});
    return ApiResponse.fromJson(json, (data) => OrderModel.fromJson(data as Map<String, dynamic>));
  }

  Future<ApiResponse<OrderModel>> updateOrderStatus(int id, String status) async {
    final json = await apiClient.post('/orders/$id/status?status=$status', {});
    return ApiResponse.fromJson(json, (data) => OrderModel.fromJson(data as Map<String, dynamic>));
  }

  Future<ApiResponse<List<OrderModel>>> fetchDriverOrders(int driverId) async {
    final json = await apiClient.get('/orders/driver/$driverId');
    return ApiResponse.fromJson(
      json,
      (data) => (data as List<dynamic>)
          .map((item) => OrderModel.fromJson(item as Map<String, dynamic>))
          .toList(),
    );
  }
}
