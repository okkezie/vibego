import 'package:flutter/material.dart';
import 'package:shared_preferences/shared_preferences.dart';

import '../models/auth_models.dart';
import '../models/user_model.dart';

class SessionStore extends ChangeNotifier {
  String? _token;
  AuthResponse? _auth;
  UserModel? _user;
  bool _initialized = false;

  String? get token => _token;
  AuthResponse? get auth => _auth;
  UserModel? get user => _user;
  bool get isAuthenticated => _token != null && _token!.isNotEmpty;
  bool get initialized => _initialized;

  Future<void> hydrate() async {
    final prefs = await SharedPreferences.getInstance();
    _token = prefs.getString('token');
    final username = prefs.getString('username');
    final role = prefs.getString('role');
    final vehicleId = prefs.getInt('vehicleId');
    if (username != null && role != null && _token != null) {
      _auth = AuthResponse(token: _token!, username: username, role: role, vehicleId: vehicleId);
    }
    _initialized = true;
    notifyListeners();
  }

  Future<void> setAuth(AuthResponse auth) async {
    _auth = auth;
    _token = auth.token;
    final prefs = await SharedPreferences.getInstance();
    await prefs.setString('token', auth.token);
    await prefs.setString('username', auth.username);
    await prefs.setString('role', auth.role);
    if (auth.vehicleId != null) {
      await prefs.setInt('vehicleId', auth.vehicleId!);
    }
    notifyListeners();
  }

  Future<void> clear() async {
    _token = null;
    _auth = null;
    _user = null;
    final prefs = await SharedPreferences.getInstance();
    await prefs.clear();
    notifyListeners();
  }

  void setUser(UserModel user) {
    _user = user;
    notifyListeners();
  }
}
