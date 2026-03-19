class DriverModel {
  DriverModel({
    required this.id,
    required this.name,
    required this.email,
    required this.status,
    required this.userId,
    this.activeOrderId,
  });

  final int id;
  final String name;
  final String email;
  final String status;
  final String? userId;
  final int? activeOrderId;

  factory DriverModel.fromJson(Map<String, dynamic> json) {
    return DriverModel(
      id: int.parse(json['id'].toString()),
      name: json['name']?.toString() ?? '',
      email: json['email']?.toString() ?? '',
      status: json['status']?.toString() ?? '',
      userId: json['userId']?.toString(),
      activeOrderId: json['activeOrderId'] == null ? null : int.tryParse(json['activeOrderId'].toString()),
    );
  }
}
