import '../models/api_response.dart';
import '../models/user_model.dart';
import 'api_client.dart';

class UserService {
  UserService(this.apiClient);

  final ApiClient apiClient;

  Future<ApiResponse<List<UserModel>>> fetchUsers() async {
    final json = await apiClient.get('/users');
    return ApiResponse.fromJson(
      json,
      (data) => (data as List<dynamic>)
          .map((item) => UserModel.fromJson(item as Map<String, dynamic>))
          .toList(),
    );
  }

  Future<ApiResponse<UserModel>> fetchUser(int id) async {
    final json = await apiClient.get('/users/$id');
    return ApiResponse.fromJson(json, (data) => UserModel.fromJson(data as Map<String, dynamic>));
  }
}
