import '../models/api_response.dart';
import '../models/location_model.dart';
import 'api_client.dart';

class LocationService {
  LocationService(this.apiClient);

  final ApiClient apiClient;

  Future<ApiResponse<LocationModel>> recordLocation(LocationModel location) async {
    final json = await apiClient.post('/locations', location.toJson());
    return ApiResponse.fromJson(json, (data) => LocationModel.fromJson(data as Map<String, dynamic>));
  }

  Future<ApiResponse<LocationModel>> fetchLatestUserLocation(int userId) async {
    final json = await apiClient.get('/locations/users/$userId/latest');
    return ApiResponse.fromJson(json, (data) => LocationModel.fromJson(data as Map<String, dynamic>));
  }

  Future<ApiResponse<LocationModel>> fetchLatestDriverLocation(int driverId) async {
    final json = await apiClient.get('/locations/drivers/$driverId/latest');
    return ApiResponse.fromJson(json, (data) => LocationModel.fromJson(data as Map<String, dynamic>));
  }

  Future<ApiResponse<List<LocationModel>>> fetchUserLocationHistory(int userId) async {
    final json = await apiClient.get('/locations/users/$userId/history');
    return ApiResponse.fromJson(
      json,
      (data) => (data as List<dynamic>)
          .map((item) => LocationModel.fromJson(item as Map<String, dynamic>))
          .toList(),
    );
  }

  Future<ApiResponse<List<LocationModel>>> fetchDriverLocationHistory(int driverId) async {
    final json = await apiClient.get('/locations/drivers/$driverId/history');
    return ApiResponse.fromJson(
      json,
      (data) => (data as List<dynamic>)
          .map((item) => LocationModel.fromJson(item as Map<String, dynamic>))
          .toList(),
    );
  }
}
