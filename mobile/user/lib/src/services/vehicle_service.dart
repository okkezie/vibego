import '../models/api_response.dart';
import '../models/vehicle_model.dart';
import 'api_client.dart';

class VehicleService {
  VehicleService(this.apiClient);

  final ApiClient apiClient;

  Future<ApiResponse<List<VehicleModel>>> fetchVehicles() async {
    final json = await apiClient.get('/vehicles');
    return ApiResponse.fromJson(
      json,
      (data) => (data as List<dynamic>)
          .map((item) => VehicleModel.fromJson(item as Map<String, dynamic>))
          .toList(),
    );
  }

  Future<ApiResponse<VehicleModel>> fetchVehicle(int id) async {
    final json = await apiClient.get('/vehicles/$id');
    return ApiResponse.fromJson(json, (data) => VehicleModel.fromJson(data as Map<String, dynamic>));
  }
}
