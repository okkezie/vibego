import 'dart:async';

import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../models/auth_models.dart';
import '../models/driver_model.dart';
import '../models/location_model.dart';
import '../models/notification_model.dart';
import '../models/order_model.dart';
import '../models/request_model.dart';
import '../models/user_model.dart';
import '../models/vehicle_model.dart';
import '../services/api_client.dart';
import '../services/repository.dart';
import '../services/ws_service.dart';
import 'app_state.dart';
import 'session_store.dart';

class AppController {
  AppController(this.sessionStore)
      : apiClient = ApiClient(sessionStore),
        repository = Repository(ApiClient(sessionStore));

  static AppController of(BuildContext context) => Provider.of<AppController>(context, listen: false);

  final SessionStore sessionStore;
  final ApiClient apiClient;
  final Repository repository;
  WsService? _wsService;
  StreamSubscription<Map<String, dynamic>>? _wsSubscription;

  final AppState state = AppState();

  Future<void> initialize() async {
    if (!sessionStore.initialized) {
      await sessionStore.hydrate();
    }
  }

  void connectRealtime() {
    _wsService ??= WsService(sessionStore);
    _wsSubscription?.cancel();
    _wsSubscription = _wsService?.events.listen(_handleRealtimeEvent);
    _wsService?.connect();
  }

  void disconnectRealtime() {
    _wsSubscription?.cancel();
    _wsSubscription = null;
    _wsService?.disconnect();
  }

  Future<void> login(String username, String password, {int? vehicleId}) async {
    await _execute(() async {
      final response = await repository.login(LoginRequest(username: username, password: password, vehicleId: vehicleId));
      if (response.data != null) {
        await sessionStore.setAuth(response.data!);
        connectRealtime();
      }
    });
    if (state.error != null) {
      throw Exception(state.error);
    }
  }

  Future<void> register(String username, String password, String email, String role) async {
    await _execute(() async {
      final response = await repository.register(
        RegisterRequest(username: username, password: password, email: email, role: role),
      );
      if (response.data != null) {
        await sessionStore.setAuth(response.data!);
        connectRealtime();
      }
    });
    if (state.error != null) {
      throw Exception(state.error);
    }
  }

  Future<void> loadRequests() async {
    await _execute(() async {
      final response = await repository.fetchRequests();
      state.setRequests(response.data ?? []);
    });
  }

  Future<void> loadOrdersForDriver(int driverId) async {
    await _execute(() async {
      final response = await repository.fetchDriverOrders(driverId);
      state.setOrders(response.data ?? []);
    });
  }

  Future<void> loadNotifications(int driverId) async {
    await _execute(() async {
      final response = await repository.fetchDriverNotifications(driverId);
      state.setNotifications(response.data ?? []);
    });
  }

  Future<void> loadUsers() async {
    await _execute(() async {
      final response = await repository.fetchUsers();
      state.setUsers(response.data ?? []);
    });
  }

  Future<void> loadDrivers() async {
    await _execute(() async {
      final response = await repository.fetchDrivers();
      state.setDrivers(response.data ?? []);
    });
  }

  Future<void> loadVehicles() async {
    await _execute(() async {
      final response = await repository.fetchVehicles();
      state.setVehicles(response.data ?? []);
    });
  }

  Future<void> loadUserLocationHistory(int userId) async {
    await _execute(() async {
      final response = await repository.fetchUserLocationHistory(userId);
      state.setLocationHistory(response.data ?? []);
    });
  }

  Future<void> loadDriverLocationHistory(int driverId) async {
    await _execute(() async {
      final response = await repository.fetchDriverLocationHistory(driverId);
      state.setLocationHistory(response.data ?? []);
    });
  }

  Future<void> createRequest(RequestModel request) async {
    await _execute(() async {
      final response = await repository.createRequest(request);
      if (response.data != null) {
        state.setRequests([response.data!, ...state.requests]);
      }
    });
  }

  Future<void> updateRequestStatus(int requestId, String status) async {
    await _execute(() async {
      final response = await repository.updateRequestStatus(requestId, status);
      if (response.data != null) {
        final updated = response.data!;
        final list = state.requests.map((item) => item.id == updated.id ? updated : item).toList();
        state.setRequests(List<RequestModel>.from(list));
      }
    });
  }

  Future<void> createOrder(OrderModel order) async {
    await _execute(() async {
      final response = await repository.createOrder(order);
      if (response.data != null) {
        state.setOrders([response.data!, ...state.orders]);
      }
    });
  }

  Future<void> cancelOrder(int orderId) async {
    await _execute(() async {
      final response = await repository.cancelOrder(orderId);
      if (response.data != null) {
        final updated = response.data!;
        final list = state.orders.map((item) => item.id == updated.id ? updated : item).toList();
        state.setOrders(List<OrderModel>.from(list));
      }
    });
  }

  Future<void> updateOrderStatus(int orderId, String status) async {
    await _execute(() async {
      final response = await repository.updateOrderStatus(orderId, status);
      if (response.data != null) {
        final updated = response.data!;
        final list = state.orders.map((item) => item.id == updated.id ? updated : item).toList();
        state.setOrders(List<OrderModel>.from(list));
      }
    });
  }

  Future<void> respondNotification(int notificationId, bool accept, int driverId) async {
    await _execute(() async {
      final response = await repository.respondToNotification(notificationId, accept, driverId);
      if (response.data != null) {
        final updated = response.data!;
        final list = state.notifications.map((item) => item.id == updated.id ? updated : item).toList();
        state.setNotifications(List<NotificationModel>.from(list));
      }
    });
  }

  Future<void> recordLocation(LocationModel location) async {
    await _execute(() async {
      await repository.recordLocation(location);
    });
  }

  void _handleRealtimeEvent(Map<String, dynamic> event) {
    final type = event['type']?.toString() ?? 'EVENT';
    final message = event['message']?.toString() ?? '';
    state.addRealtimeMessage('$type: $message');

    if (type.contains('REQUEST')) {
      loadRequests();
    }
    if (type.contains('NOTIFICATION')) {
      final driverId = sessionStore.auth?.vehicleId ?? 1;
      loadNotifications(driverId);
    }
    if (type.contains('ORDER')) {
      final driverId = sessionStore.auth?.vehicleId ?? 1;
      loadOrdersForDriver(driverId);
    }
  }

  Future<void> _execute(Future<void> Function() action) async {
    state.setLoading(true);
    state.setError(null);
    try {
      await action();
    } catch (error) {
      state.setError(error.toString());
    } finally {
      state.setLoading(false);
    }
  }
}
