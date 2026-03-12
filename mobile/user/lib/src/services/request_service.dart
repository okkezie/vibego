import '../models/api_response.dart';
import '../models/request_model.dart';
import 'api_client.dart';

class RequestService {
  RequestService(this.apiClient);

  final ApiClient apiClient;

  Future<ApiResponse<RequestModel>> createRequest(RequestModel request) async {
    final json = await apiClient.post('/requests', request.toJson());
    return ApiResponse.fromJson(json, (data) => RequestModel.fromJson(data as Map<String, dynamic>));
  }

  Future<ApiResponse<List<RequestModel>>> fetchRequests() async {
    final json = await apiClient.get('/requests');
    return ApiResponse.fromJson(
      json,
      (data) => (data as List<dynamic>)
          .map((item) => RequestModel.fromJson(item as Map<String, dynamic>))
          .toList(),
    );
  }

  Future<ApiResponse<RequestModel>> fetchRequestStatus(int id) async {
    final json = await apiClient.get('/requests/$id/status');
    return ApiResponse.fromJson(json, (data) => RequestModel.fromJson(data as Map<String, dynamic>));
  }

  Future<ApiResponse<RequestModel>> updateRequestStatus(int id, String status) async {
    final json = await apiClient.patch('/requests/$id/status', query: {'status': status});
    return ApiResponse.fromJson(json, (data) => RequestModel.fromJson(data as Map<String, dynamic>));
  }
}
