import 'dart:async';

import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../models/conversation.dart';
import '../models/message.dart';
import '../services/api_client.dart';
import '../services/messaging_api.dart';
import '../state/auth_controller.dart';
import '../state/inbox_controller.dart';
import '../theme/app_theme.dart';
import '../utils/format.dart';
import '../utils/merge_messages.dart';
import '../widgets/error_banner.dart';
import '../widgets/user_avatar.dart';

/// One conversation. New messages are fetched every few seconds while the screen is open.
class ChatScreen extends StatefulWidget {
  final Conversation conversation;
  final InboxController inbox;
  const ChatScreen({super.key, required this.conversation, required this.inbox});

  @override
  State<ChatScreen> createState() => _ChatScreenState();
}

class _ChatScreenState extends State<ChatScreen> with WidgetsBindingObserver {
  static const _refreshEvery = Duration(seconds: 4);
  late final MessagingApi _api;
  final _draft = TextEditingController();
  List<Message>? _messages;
  String? _error;
  bool _sending = false;
  bool _refreshing = false;
  Timer? _timer;

  String get _id => widget.conversation.conversationId;

  @override
  void initState() {
    super.initState();
    _api = context.read<MessagingApi>();
    WidgetsBinding.instance.addObserver(this);
    _loadFirst();
    _startTimer();
  }

  @override
  void dispose() {
    WidgetsBinding.instance.removeObserver(this);
    _timer?.cancel();
    _draft.dispose();
    super.dispose();
  }

  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    if (state == AppLifecycleState.resumed) {
      _startTimer();
      _refresh();
    } else if (state == AppLifecycleState.paused) {
      _timer?.cancel();
    }
  }

  void _startTimer() {
    _timer?.cancel();
    _timer = Timer.periodic(_refreshEvery, (_) => _refresh());
  }

  Future<void> _loadFirst() async {
    try {
      final list = await _api.messages(_id);
      if (!mounted) return;
      setState(() {
        _messages = list;
        _error = null;
      });
      _markRead();
    } on ApiException catch (problem) {
      if (mounted) setState(() => _error = problem.message);
    }
  }

  /// Everything from the last message we have; the server includes that one again and mergeMessages drops it.
  Future<void> _refresh() async {
    final current = _messages;
    if (_refreshing || current == null || current.isEmpty) {
      if (current != null && current.isEmpty && !_refreshing) await _loadFirstQuietly();
      return;
    }
    _refreshing = true;
    try {
      final incoming = await _api.messages(_id, since: current.last.createdAt);
      if (!mounted || incoming.isEmpty) return;
      final me = context.read<AuthController>().user?.userId;
      setState(() => _messages = mergeMessages(_messages ?? const [], incoming));
      if (incoming.any((m) => m.senderId != me)) _markRead();
    } on ApiException {
      // The next refresh tries again; the screen keeps what it has.
    } finally {
      _refreshing = false;
    }
  }

  Future<void> _loadFirstQuietly() async {
    try {
      final list = await _api.messages(_id);
      if (mounted && list.isNotEmpty) {
        setState(() => _messages = list);
        _markRead();
      }
    } on ApiException {
      // Try again at the next refresh.
    }
  }

  Future<void> _markRead() async {
    try {
      await _api.markRead(_id);
      widget.inbox.markReadLocally(_id);
    } on ApiException {
      // Not important enough to bother the person.
    }
  }

  Future<void> _send() async {
    final text = _draft.text.trim();
    if (text.isEmpty || _sending) return;
    setState(() {
      _sending = true;
      _error = null;
    });
    try {
      final message = await _api.send(_id, text);
      if (!mounted) return;
      setState(() {
        _messages = mergeMessages(_messages ?? const [], [message]);
        _draft.clear();
      });
      widget.inbox.applySent(message);
    } on ApiException catch (problem) {
      if (mounted) setState(() => _error = problem.fieldErrors['body'] ?? problem.message);
    } finally {
      if (mounted) setState(() => _sending = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final me = context.watch<AuthController>().user?.userId;
    final other = widget.conversation.other;
    final messages = _messages;
    return Scaffold(
      appBar: AppBar(
        titleSpacing: 0,
        title: Row(children: [
          UserAvatar(user: other, size: 34),
          const SizedBox(width: 10),
          Expanded(
            child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
              Text(other.name, maxLines: 1, overflow: TextOverflow.ellipsis, style: const TextStyle(fontSize: 16, fontWeight: FontWeight.bold)),
              Text('@${other.username}', style: const TextStyle(fontSize: 12, color: AppColors.muted, fontWeight: FontWeight.normal)),
            ]),
          ),
        ]),
      ),
      body: Column(
        children: [
          Expanded(
            child: messages == null
                ? (_error != null ? Center(child: Padding(padding: const EdgeInsets.all(24), child: ErrorBanner(_error!))) : const Center(child: CircularProgressIndicator()))
                : messages.isEmpty
                    ? Center(child: Text('Say hello to ${other.name}.', style: const TextStyle(color: AppColors.muted)))
                    : ListView.builder(
                        reverse: true, // the newest message sits at the bottom, next to the keyboard
                        padding: const EdgeInsets.all(12),
                        itemCount: messages.length,
                        itemBuilder: (_, index) {
                          final message = messages[messages.length - 1 - index];
                          return _Bubble(message: message, mine: message.senderId == me);
                        },
                      ),
          ),
          if (_error != null && messages != null) Padding(padding: const EdgeInsets.fromLTRB(12, 0, 12, 8), child: ErrorBanner(_error!)),
          SafeArea(
            top: false,
            child: Container(
              color: AppColors.surface,
              padding: const EdgeInsets.fromLTRB(12, 8, 8, 8),
              child: Row(crossAxisAlignment: CrossAxisAlignment.end, children: [
                Expanded(
                  child: TextField(
                    controller: _draft,
                    minLines: 1,
                    maxLines: 5,
                    maxLength: 2000,
                    textCapitalization: TextCapitalization.sentences,
                    decoration: const InputDecoration(hintText: 'Write a message…', counterText: '', isDense: true),
                  ),
                ),
                const SizedBox(width: 4),
                IconButton.filled(
                  tooltip: 'Send',
                  onPressed: _sending ? null : _send,
                  icon: _sending ? const SizedBox(height: 18, width: 18, child: CircularProgressIndicator(strokeWidth: 2, color: Colors.white)) : const Icon(Icons.send),
                ),
              ]),
            ),
          ),
        ],
      ),
    );
  }
}

class _Bubble extends StatelessWidget {
  final Message message;
  final bool mine;
  const _Bubble({required this.message, required this.mine});

  @override
  Widget build(BuildContext context) {
    return Align(
      alignment: mine ? Alignment.centerRight : Alignment.centerLeft,
      child: Container(
        margin: const EdgeInsets.symmetric(vertical: 3),
        padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
        constraints: BoxConstraints(maxWidth: MediaQuery.of(context).size.width * 0.78),
        decoration: BoxDecoration(
          color: mine ? AppColors.primary : AppColors.banner,
          borderRadius: BorderRadius.circular(12),
        ),
        child: Column(crossAxisAlignment: CrossAxisAlignment.end, mainAxisSize: MainAxisSize.min, children: [
          Text(message.body, style: TextStyle(color: mine ? Colors.white : AppColors.text)),
          const SizedBox(height: 2),
          Text(formatClock(message.createdAt), style: TextStyle(fontSize: 10, color: mine ? Colors.white70 : AppColors.muted)),
        ]),
      ),
    );
  }
}
