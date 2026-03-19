class LocationModel {
  LocationModel({
    this.id,
    this.userId,
    this.driverId,
    this.vehicleId,
    required this.latitude,
    required this.longitude,
    this.active,
    this.recordedAt,
  });

  final int? id;
  final int? userId;
  final int? driverId;
  final int? vehicleId;
  final double latitude;
  final double longitude;
  final bool? active;
  final DateTime? recordedAt;

  factory LocationModel.fromJson(Map<String, dynamic> json) {
    return LocationModel(
      id: json['id'] == null ? null : int.parse(json['id'].toString()),
      userId: json['userId'] == null ? null : int.parse(json['userId'].toString()),
      driverId: json['driverId'] == null ? null : int.parse(json['driverId'].toString()),
      vehicleId: json['vehicleId'] == null ? null : int.parse(json['vehicleId'].toString()),
      latitude: double.tryParse(json['latitude'].toString()) ?? 0,
      longitude: double.tryParse(json['longitude'].toString()) ?? 0,
      active: json['active'] == null ? null : json['active'] == true,
      recordedAt: _parseDate(json['recordedAt']),
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'userId': userId,
      'driverId': driverId,
      'vehicleId': vehicleId,
      'latitude': latitude,
      'longitude': longitude,
      'active': active,
      'recordedAt': recordedAt?.toIso8601String(),
    };
  }

  static DateTime? _parseDate(Object? value) {
    if (value == null) return null;
    return DateTime.tryParse(value.toString());
  }
}
