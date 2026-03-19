class ApiResponse<T> {
  ApiResponse({required this.message, this.data});

  final String message;
  final T? data;

  factory ApiResponse.fromJson(
    Map<String, dynamic> json,
    T Function(Object? json) converter,
  ) {
    return ApiResponse<T>(
      message: json['message']?.toString() ?? '',
      data: json['data'] == null ? null : converter(json['data']),
    );
  }
}
