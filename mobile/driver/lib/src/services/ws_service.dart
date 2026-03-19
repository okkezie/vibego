import 'dart:async';
import 'dart:convert';

import 'package:stomp_dart_client/stomp_dart_client.dart';

import '../constants.dart';
import '../state/session_store.dart';

class WsService {
  WsService(this.sessionStore);

  final SessionStore sessionStore;
  StompClient? _client;

  final StreamController<Map<String, dynamic>> _events = StreamController.broadcast();

  Stream<Map<String, dynamic>> get events => _events.stream;

  void connect() {
    disconnect();
    final token = sessionStore.token;
    _client = StompClient(
      config: StompConfig(
        url: _buildUrl(token),
        onConnect: _onConnect,
        beforeConnect: () async {
          await Future<void>.delayed(const Duration(milliseconds: 200));
        },
        onWebSocketError: (dynamic error) {
          _events.add({'type': 'ERROR', 'message': error.toString()});
        },
        onStompError: (StompFrame frame) {
          _events.add({'type': 'ERROR', 'message': frame.body});
        },
        onDisconnect: (_) {
          _events.add({'type': 'DISCONNECTED', 'message': 'Disconnected from realtime updates'});
        },
        onDebugMessage: (_) {},
      ),
    );
    _client?.activate();
  }

  void disconnect() {
    _client?.deactivate();
    _client = null;
  }

  void _onConnect(StompFrame frame) {
    _events.add({'type': 'CONNECTED', 'message': 'Realtime updates connected'});
    _subscribe('/user/queue/requests');
    _subscribe('/user/queue/orders');
    _subscribe('/user/queue/notifications');
    _subscribe('/user/queue/locations');
  }

  void _subscribe(String destination) {
    _client?.subscribe(
      destination: destination,
      callback: (frame) {
        if (frame.body == null) return;
        final payload = jsonDecode(frame.body!) as Map<String, dynamic>;
        _events.add(payload);
      },
    );
  }

  String _buildUrl(String? token) {
    final query = token == null || token.isEmpty ? '' : '?token=$token';
    return '${VibegoConstants.wsBase}$query';
  }

  void dispose() {
    _events.close();
  }
}
