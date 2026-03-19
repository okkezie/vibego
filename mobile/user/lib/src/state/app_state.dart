import 'package:flutter/material.dart';

import '../models/notification_model.dart';
import '../models/order_model.dart';
import '../models/request_model.dart';
import '../models/driver_model.dart';
import '../models/location_model.dart';
import '../models/user_model.dart';
import '../models/vehicle_model.dart';

class AppState extends ChangeNotifier {
  bool loading = false;
  String? error;
  List<RequestModel> requests = [];
  List<OrderModel> orders = [];
  List<NotificationModel> notifications = [];
  List<UserModel> users = [];
  List<DriverModel> drivers = [];
  List<VehicleModel> vehicles = [];
  List<LocationModel> locationHistory = [];
  int? selectedDriverId;
  int? selectedUserId;
  int? selectedVehicleId;
  List<String> realtimeFeed = [];

  void setLoading(bool value) {
    loading = value;
    notifyListeners();
  }

  void setError(String? message) {
    error = message;
    notifyListeners();
  }

  void setRequests(List<RequestModel> value) {
    requests = value;
    notifyListeners();
  }

  void setOrders(List<OrderModel> value) {
    orders = value;
    notifyListeners();
  }

  void setNotifications(List<NotificationModel> value) {
    notifications = value;
    notifyListeners();
  }

  void setUsers(List<UserModel> value) {
    users = value;
    notifyListeners();
  }

  void setDrivers(List<DriverModel> value) {
    drivers = value;
    notifyListeners();
  }

  void setVehicles(List<VehicleModel> value) {
    vehicles = value;
    notifyListeners();
  }

  void setLocationHistory(List<LocationModel> value) {
    locationHistory = value;
    notifyListeners();
  }

  void setSelectedDriver(int? driverId) {
    selectedDriverId = driverId;
    notifyListeners();
  }

  void setSelectedUser(int? userId) {
    selectedUserId = userId;
    notifyListeners();
  }

  void setSelectedVehicle(int? vehicleId) {
    selectedVehicleId = vehicleId;
    notifyListeners();
  }

  void addRealtimeMessage(String message) {
    realtimeFeed.insert(0, message);
    if (realtimeFeed.length > 20) {
      realtimeFeed.removeLast();
    }
    notifyListeners();
  }
}
