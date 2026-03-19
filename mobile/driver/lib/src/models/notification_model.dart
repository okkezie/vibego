class NotificationModel {
  NotificationModel({
    required this.id,
    required this.driverId,
    required this.requestId,
    required this.message,
    required this.type,
    required this.status,
    this.createdAt,
    this.expiresAt,
  });

  final int id;
  final int driverId;
  final int requestId;
  final String message;
  final String? type;
  final String? status;
  final DateTime? createdAt;
  final DateTime? expiresAt;

  factory NotificationModel.fromJson(Map<String, dynamic> json) {
    return NotificationModel(
      id: int.parse(json['id'].toString()),
      driverId: int.parse(json['driverId'].toString()),
      requestId: int.parse(json['requestId'].toString()),
      message: json['message']?.toString() ?? '',
      type: json['type']?.toString(),
      status: json['status']?.toString(),
      createdAt: _parseDate(json['createdAt']),
      expiresAt: _parseDate(json['expiresAt']),
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'driverId': driverId,
      'requestId': requestId,
      'message': message,
      'type': type,
      'status': status,
      'createdAt': createdAt?.toIso8601String(),
      'expiresAt': expiresAt?.toIso8601String(),
    };
  }

  static DateTime? _parseDate(Object? value) {
    if (value == null) return null;
    return DateTime.tryParse(value.toString());
  }
}
