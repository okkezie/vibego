class OrderModel {
  OrderModel({
    this.id,
    required this.requestId,
    required this.vehicleId,
    required this.driverId,
    this.status,
    this.createdAt,
    this.updatedAt,
  });

  final int? id;
  final int requestId;
  final int vehicleId;
  final int driverId;
  final String? status;
  final DateTime? createdAt;
  final DateTime? updatedAt;

  factory OrderModel.fromJson(Map<String, dynamic> json) {
    return OrderModel(
      id: json['id'] == null ? null : int.parse(json['id'].toString()),
      requestId: int.parse(json['requestId'].toString()),
      vehicleId: int.parse(json['vehicleId'].toString()),
      driverId: int.parse(json['driverId'].toString()),
      status: json['status']?.toString(),
      createdAt: _parseDate(json['createdAt']),
      updatedAt: _parseDate(json['updatedAt']),
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'requestId': requestId,
      'vehicleId': vehicleId,
      'driverId': driverId,
      'status': status,
      'createdAt': createdAt?.toIso8601String(),
      'updatedAt': updatedAt?.toIso8601String(),
    };
  }

  static DateTime? _parseDate(Object? value) {
    if (value == null) return null;
    return DateTime.tryParse(value.toString());
  }
}
