import 'dart:async';

import 'package:flutter/foundation.dart';

import '../models/conversation.dart';
import '../models/message.dart';
import '../services/api_client.dart';
import '../services/messaging_api.dart';

/// The inbox, refreshed every few seconds while the app is open.
class InboxController extends ChangeNotifier {
  final MessagingApi api;
  List<Conversation>? conversations;
  String? error;
  Timer? _timer;
  bool _disposed = false;

  InboxController(this.api);

  int get unreadTotal => (conversations ?? const []).fold(0, (sum, c) => sum + c.unreadCount);

  void startPolling({Duration every = const Duration(seconds: 8)}) {
    _timer?.cancel();
    refresh();
    _timer = Timer.periodic(every, (_) => refresh());
  }

  void stopPolling() {
    _timer?.cancel();
    _timer = null;
  }

  Future<void> refresh() async {
    try {
      final list = await api.inbox();
      if (_disposed) return;
      conversations = list;
      error = null;
    } on ApiException catch (problem) {
      if (_disposed) return;
      error = problem.message;
    }
    notifyListeners();
  }

  /// Puts a conversation in the list (for example one that was just opened) without waiting for the next refresh.
  void upsert(Conversation conversation) {
    final list = [...(conversations ?? const <Conversation>[])];
    final index = list.indexWhere((c) => c.conversationId == conversation.conversationId);
    if (index >= 0) {
      list[index] = conversation;
    } else {
      list.insert(0, conversation);
    }
    conversations = list;
    notifyListeners();
  }

  void markReadLocally(String conversationId) {
    final list = conversations;
    if (list == null) return;
    conversations = [for (final c in list) c.conversationId == conversationId ? c.copyWith(unreadCount: 0) : c];
    notifyListeners();
  }

  void applySent(Message message) {
    final list = conversations;
    if (list == null) return;
    final updated = [
      for (final c in list)
        c.conversationId == message.conversationId
            ? c.copyWith(lastMessage: message.body, lastSenderId: message.senderId, lastMessageAt: message.createdAt)
            : c,
    ]..sort((a, b) => (b.lastMessageAt ?? DateTime.fromMillisecondsSinceEpoch(0)).compareTo(a.lastMessageAt ?? DateTime.fromMillisecondsSinceEpoch(0)));
    conversations = updated;
    notifyListeners();
  }

  @override
  void dispose() {
    _disposed = true;
    _timer?.cancel();
    super.dispose();
  }
}
