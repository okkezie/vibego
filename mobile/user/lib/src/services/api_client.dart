import 'dart:convert';

import 'package:http/http.dart' as http;

import '../constants.dart';
import '../state/session_store.dart';

class ApiClient {
  ApiClient(this.sessionStore);

  final SessionStore sessionStore;

  Uri buildUri(String path, [Map<String, String>? query]) {
    return Uri.parse('${VibegoConstants.apiBase}$path').replace(queryParameters: query);
  }

  Future<Map<String, dynamic>> get(String path, {Map<String, String>? query}) async {
    final response = await http.get(buildUri(path, query), headers: _headers());
    return _decode(response);
  }

  Future<Map<String, dynamic>> post(String path, Object body, {Map<String, String>? query}) async {
    final response = await http.post(
      buildUri(path, query),
      headers: _headers(),
      body: jsonEncode(body),
    );
    return _decode(response);
  }

  Future<Map<String, dynamic>> patch(String path, {Map<String, String>? query}) async {
    final response = await http.patch(buildUri(path, query), headers: _headers());
    return _decode(response);
  }

  Future<Map<String, dynamic>> put(String path, Object body) async {
    final response = await http.put(
      buildUri(path),
      headers: _headers(),
      body: jsonEncode(body),
    );
    return _decode(response);
  }

  Future<Map<String, dynamic>> delete(String path) async {
    final response = await http.delete(buildUri(path), headers: _headers());
    return _decode(response);
  }

  Map<String, String> _headers() {
    final token = sessionStore.token;
    return {
      'Content-Type': 'application/json',
      if (token != null && token.isNotEmpty) 'Authorization': 'Bearer $token',
    };
  }

  Map<String, dynamic> _decode(http.Response response) {
    final Map<String, dynamic> decoded = jsonDecode(response.body) as Map<String, dynamic>;
    if (response.statusCode >= 400) {
      final message = decoded['message']?.toString() ?? 'Request failed';
      throw ApiException(message, response.statusCode);
    }
    return decoded;
  }
}

class ApiException implements Exception {
  ApiException(this.message, this.statusCode);

  final String message;
  final int statusCode;

  @override
  String toString() => 'ApiException($statusCode): $message';
}
