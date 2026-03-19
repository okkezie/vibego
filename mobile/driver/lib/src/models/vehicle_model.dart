class VehicleModel {
  VehicleModel({
    required this.id,
    required this.name,
    required this.status,
    required this.capacity,
  });

  final int id;
  final String name;
  final String status;
  final double capacity;

  factory VehicleModel.fromJson(Map<String, dynamic> json) {
    return VehicleModel(
      id: int.parse(json['id'].toString()),
      name: json['name']?.toString() ?? '',
      status: json['status']?.toString() ?? '',
      capacity: double.tryParse(json['capacity'].toString()) ?? 0,
    );
  }
}
