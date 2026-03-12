class RequestModel {
  RequestModel({
    this.id,
    required this.userId,
    required this.packageType,
    required this.weight,
    required this.fragility,
    required this.description,
    required this.urgency,
    required this.category,
    required this.pickupLocation,
    required this.pickupLatitude,
    required this.pickupLongitude,
    required this.deliveryLocation,
    required this.deliveryLatitude,
    required this.deliveryLongitude,
    this.orderId,
    this.orderStatus,
    this.status,
    this.driversNotified,
    this.driversAccepted,
    this.driversFound,
    this.callbackUrl,
  });

  final int? id;
  final String userId;
  final String packageType;
  final double weight;
  final bool fragility;
  final String description;
  final String urgency;
  final String category;
  final String pickupLocation;
  final double pickupLatitude;
  final double pickupLongitude;
  final String deliveryLocation;
  final double deliveryLatitude;
  final double deliveryLongitude;
  final int? orderId;
  final String? orderStatus;
  final String? status;
  final int? driversNotified;
  final int? driversAccepted;
  final int? driversFound;
  final String? callbackUrl;

  factory RequestModel.fromJson(Map<String, dynamic> json) {
    return RequestModel(
      id: json['id'] == null ? null : int.parse(json['id'].toString()),
      userId: json['userId']?.toString() ?? '',
      packageType: json['packageType']?.toString() ?? '',
      weight: double.tryParse(json['weight'].toString()) ?? 0,
      fragility: json['fragility'] == true,
      description: json['description']?.toString() ?? '',
      urgency: json['urgency']?.toString() ?? '',
      category: json['category']?.toString() ?? '',
      pickupLocation: json['pickupLocation']?.toString() ?? '',
      pickupLatitude: double.tryParse(json['pickupLatitude'].toString()) ?? 0,
      pickupLongitude: double.tryParse(json['pickupLongitude'].toString()) ?? 0,
      deliveryLocation: json['deliveryLocation']?.toString() ?? '',
      deliveryLatitude: double.tryParse(json['deliveryLatitude'].toString()) ?? 0,
      deliveryLongitude: double.tryParse(json['deliveryLongitude'].toString()) ?? 0,
      orderId: json['orderId'] == null ? null : int.parse(json['orderId'].toString()),
      orderStatus: json['orderStatus']?.toString(),
      status: json['status']?.toString(),
      driversNotified: json['driversNotified'] == null ? null : int.parse(json['driversNotified'].toString()),
      driversAccepted: json['driversAccepted'] == null ? null : int.parse(json['driversAccepted'].toString()),
      driversFound: json['driversFound'] == null ? null : int.parse(json['driversFound'].toString()),
      callbackUrl: json['callbackUrl']?.toString(),
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'userId': userId,
      'packageType': packageType,
      'weight': weight,
      'fragility': fragility,
      'description': description,
      'urgency': urgency,
      'category': category,
      'pickupLocation': pickupLocation,
      'pickupLatitude': pickupLatitude,
      'pickupLongitude': pickupLongitude,
      'deliveryLocation': deliveryLocation,
      'deliveryLatitude': deliveryLatitude,
      'deliveryLongitude': deliveryLongitude,
      'orderId': orderId,
      'orderStatus': orderStatus,
      'status': status,
      'driversNotified': driversNotified,
      'driversAccepted': driversAccepted,
      'driversFound': driversFound,
      'callbackUrl': callbackUrl,
    };
  }
}
