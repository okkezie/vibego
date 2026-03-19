import '../models/api_response.dart';
import '../models/notification_model.dart';
import 'api_client.dart';

class NotificationService {
  NotificationService(this.apiClient);

  final ApiClient apiClient;

  Future<ApiResponse<List<NotificationModel>>> fetchDriverNotifications(int driverId) async {
    final json = await apiClient.get('/notifications/driver/$driverId');
    return ApiResponse.fromJson(
      json,
      (data) => (data as List<dynamic>)
          .map((item) => NotificationModel.fromJson(item as Map<String, dynamic>))
          .toList(),
    );
  }

  Future<ApiResponse<NotificationModel>> respondToNotification(int id, bool accept, int driverId) async {
    final json = await apiClient.post(
      '/notifications/$id/respond',
      {},
      query: {
        'accept': accept.toString(),
        'driverId': driverId.toString(),
      },
    );
    return ApiResponse.fromJson(json, (data) => NotificationModel.fromJson(data as Map<String, dynamic>));
  }
}
