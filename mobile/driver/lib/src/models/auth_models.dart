class AuthResponse {
  AuthResponse({
    required this.token,
    required this.username,
    required this.role,
    this.vehicleId,
  });

  final String token;
  final String username;
  final String role;
  final int? vehicleId;

  factory AuthResponse.fromJson(Map<String, dynamic> json) {
    return AuthResponse(
      token: json['token']?.toString() ?? '',
      username: json['username']?.toString() ?? '',
      role: json['role']?.toString() ?? '',
      vehicleId: json['vehicleId'] == null ? null : int.tryParse(json['vehicleId'].toString()),
    );
  }

  AuthResponse copyWith({
    String? token,
    String? username,
    String? role,
    int? vehicleId,
  }) {
    return AuthResponse(
      token: token ?? this.token,
      username: username ?? this.username,
      role: role ?? this.role,
      vehicleId: vehicleId ?? this.vehicleId,
    );
  }
}

class LoginRequest {
  LoginRequest({required this.username, required this.password, this.vehicleId});

  final String username;
  final String password;
  final int? vehicleId;

  Map<String, dynamic> toJson() {
    return {
      'username': username,
      'password': password,
      'vehicleId': vehicleId,
    };
  }
}

class RegisterRequest {
  RegisterRequest({
    required this.username,
    required this.password,
    required this.email,
    required this.role,
  });

  final String username;
  final String password;
  final String email;
  final String role;

  Map<String, dynamic> toJson() {
    return {
      'username': username,
      'password': password,
      'email': email,
      'role': role,
    };
  }
}
