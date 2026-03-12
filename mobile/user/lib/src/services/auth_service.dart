import '../models/api_response.dart';
import '../models/auth_models.dart';
import 'api_client.dart';

class AuthService {
  AuthService(this.apiClient);

  final ApiClient apiClient;

  Future<ApiResponse<AuthResponse>> login(LoginRequest request) async {
    final json = await apiClient.post('/auth/login', request.toJson());
    return ApiResponse.fromJson(json, (data) => AuthResponse.fromJson(data as Map<String, dynamic>));
  }

  Future<ApiResponse<AuthResponse>> register(RegisterRequest request) async {
    final json = await apiClient.post('/auth/register', request.toJson());
    return ApiResponse.fromJson(json, (data) => AuthResponse.fromJson(data as Map<String, dynamic>));
  }
}
