// Bright Ideas — Service réseau Flutter (message_stream) communiquant avec l'API REST.
import 'dart:async';
import 'dart:convert';

import 'bright_ideas_api.dart';

/// Real-time messages. Keeps one Server-Sent Events connection open to the API and hands every new message
/// (as a map: messageId, conversationId, senderId, body, createdAt) to whoever listens to [messages].
class MessageStream {
  MessageStream(this._api);

  final BrightIdeasApi _api;
  final StreamController<Map<String, dynamic>> _controller = StreamController<Map<String, dynamic>>.broadcast();
  bool _running = false;

  final StreamController<Map<String, dynamic>> _notifications = StreamController<Map<String, dynamic>>.broadcast();

  Stream<Map<String, dynamic>> get messages => _controller.stream;

  /// Likes, replies, gifts, team invitations and staff decisions, the moment they happen.
  Stream<Map<String, dynamic>> get notifications => _notifications.stream;

  /// Call after signing in. Reconnects by itself if the connection drops.
  void start() {
    if (_running) return;
    _running = true;
    _loop();
  }

  /// Call after signing out.
  void stop() => _running = false;

  // Méthode _loop : traite cette action ou construit l'interface.
  Future<void> _loop() async {
    while (_running) {
      try {
        String? event;
        await for (final line in _api.messageLines()) {
          if (!_running) break;
          if (line.startsWith('event:')) {
            event = line.substring(6).trim();
          } else if (line.startsWith('data:') && (event == 'message' || event == 'notification')) {
            final decoded = jsonDecode(line.substring(5).trim());
            if (decoded is Map<String, dynamic>) (event == 'message' ? _controller : _notifications).add(decoded);
            event = null;
          }
        }
      } catch (_) {
        // The connection dropped or the server is not reachable: try again below.
      }
      if (_running) await Future<void>.delayed(const Duration(seconds: 3));
    }
  }
}
