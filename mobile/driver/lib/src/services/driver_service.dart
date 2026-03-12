import '../models/api_response.dart';
import '../models/driver_model.dart';
import 'api_client.dart';

class DriverService {
  DriverService(this.apiClient);

  final ApiClient apiClient;

  Future<ApiResponse<List<DriverModel>>> fetchDrivers() async {
    final json = await apiClient.get('/drivers');
    return ApiResponse.fromJson(
      json,
      (data) => (data as List<dynamic>)
          .map((item) => DriverModel.fromJson(item as Map<String, dynamic>))
          .toList(),
    );
  }

  Future<ApiResponse<DriverModel>> fetchDriver(int id) async {
    final json = await apiClient.get('/drivers/$id');
    return ApiResponse.fromJson(json, (data) => DriverModel.fromJson(data as Map<String, dynamic>));
  }
}
