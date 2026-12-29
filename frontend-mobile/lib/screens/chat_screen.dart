// Bright Ideas — Écran Flutter (chat_screen) de l'application mobile Android.
import 'dart:async';

import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../config/app_theme.dart';
import '../config/strings.dart';
import '../services/api_client.dart';
import '../services/bright_ideas_api.dart';
import '../services/message_stream.dart';
import '../state/session_controller.dart';
import '../widgets/state_messages.dart';

/// One conversation (private or group). New messages appear the moment they are sent.
class ChatScreen extends StatefulWidget {
  const ChatScreen({super.key, required this.conversation});
  final Map<String, dynamic> conversation;

  @override
  State<ChatScreen> createState() => _ChatScreenState();
}

// Classe _ChatScreenState : gère l'affichage ou la logique associée.
class _ChatScreenState extends State<ChatScreen> {
  final _input = TextEditingController();
  final _scroll = ScrollController();
  List<Map<String, dynamic>>? _messages;
  StreamSubscription<Map<String, dynamic>>? _live;
  Timer? _safetyNet;
  String? _error;
  bool _sending = false;

  String get _id => '${widget.conversation['conversationId']}';
  bool get _isGroup => widget.conversation['group'] == true;
  Map<String, dynamic> get _other => (widget.conversation['other'] as Map<String, dynamic>?) ?? const <String, dynamic>{};
  String get _title => _isGroup ? '${widget.conversation['title']}' : '${_other['name'] ?? ''}';

  // Méthode _nameOf : traite cette action ou construit l'interface.
  String _nameOf(String? userId) {
    final members = (widget.conversation['members'] as List<dynamic>?) ?? const [];
    for (final member in members) {
      if (member is Map<String, dynamic> && member['userId'] == userId) return '${member['name']}';
    }
    return '';
  }

  @override
  // Méthode initState : traite cette action ou construit l'interface.
  void initState() {
    super.initState();
    _load();
    _live = context.read<MessageStream>().messages.listen((message) {
      if (message['conversationId'] != _id) return;
      _add(message);
      if (message['senderId'] != context.read<SessionController>().user?.userId) _markRead();
    });
    _safetyNet = Timer.periodic(const Duration(seconds: 30), (_) => _load());
  }

  @override
  // Méthode dispose : traite cette action ou construit l'interface.
  void dispose() {
    _live?.cancel();
    _safetyNet?.cancel();
    _input.dispose();
    _scroll.dispose();
    super.dispose();
  }

  // Méthode _load : traite cette action ou construit l'interface.
  Future<void> _load() async {
    final api = context.read<BrightIdeasApi>();
    try {
      final list = await api.messages(_id);
      if (!mounted) return;
      setState(() {
        _messages = list;
        _error = null;
      });
      _markRead();
      _toBottom();
    } on ApiException catch (problem) {
      if (mounted) setState(() => _error = problem.message);
    }
  }

  // Méthode _markRead : traite cette action ou construit l'interface.
  void _markRead() {
    context.read<BrightIdeasApi>().markConversationRead(_id).catchError((Object _) {});
  }

  /// A message already on screen is never added twice.
  void _add(Map<String, dynamic> message) {
    final current = _messages ?? <Map<String, dynamic>>[];
    if (current.any((item) => item['messageId'] == message['messageId'])) return;
    setState(() => _messages = [...current, message]);
    _toBottom();
  }

  // Méthode _toBottom : traite cette action ou construit l'interface.
  void _toBottom() {
    WidgetsBinding.instance.addPostFrameCallback((_) {
      if (_scroll.hasClients) _scroll.jumpTo(_scroll.position.maxScrollExtent);
    });
  }

  // Méthode _send : traite cette action ou construit l'interface.
  Future<void> _send() async {
    final text = _input.text.trim();
    if (text.isEmpty || _sending) return;
    setState(() => _sending = true);
    try {
      final message = await context.read<BrightIdeasApi>().sendMessage(_id, text);
      _input.clear();
      _add(message);
    } on ApiException catch (problem) {
      if (mounted) setState(() => _error = problem.errors['body'] ?? problem.message);
    } finally {
      if (mounted) setState(() => _sending = false);
    }
  }

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    final me = context.read<SessionController>().user?.userId;
    final members = (widget.conversation['members'] as List<dynamic>?)?.length ?? 0;
    return Scaffold(
      appBar: AppTheme.appBar(title: _isGroup ? '$_title · $members ${tr('members')}' : _title),
      body: SafeArea(
        child: Column(
          children: [
            Expanded(
              child: _messages == null
                  ? (_error != null ? Padding(padding: const EdgeInsets.all(16), child: ErrorMessage(message: _error!, onRetry: _load)) : const Loading())
                  : ListView.builder(
                      controller: _scroll,
                      padding: const EdgeInsets.all(12),
                      itemCount: _messages!.length,
                      itemBuilder: (context, index) {
                        final message = _messages![index];
                        final mine = message['senderId'] == me;
                        return Align(
                          alignment: mine ? Alignment.centerRight : Alignment.centerLeft,
                          child: Container(
                            margin: const EdgeInsets.symmetric(vertical: 3),
                            padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
                            constraints: BoxConstraints(maxWidth: MediaQuery.of(context).size.width * 0.75),
                            decoration: BoxDecoration(
                              color: mine ? AppColors.primary : AppColors.surface,
                              borderRadius: BorderRadius.circular(14),
                              border: mine ? null : Border.all(color: AppColors.border),
                            ),
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                if (_isGroup && !mine)
                                  Text(_nameOf(message['senderId'] as String?), style: const TextStyle(color: AppColors.muted, fontSize: 12, fontWeight: FontWeight.w700)),
                                Text('${message['body']}', style: TextStyle(color: mine ? Colors.white : AppColors.text)),
                              ],
                            ),
                          ),
                        );
                      },
                    ),
            ),
            if (_error != null && _messages != null)
              Padding(padding: const EdgeInsets.symmetric(horizontal: 12), child: Text(_error!, style: const TextStyle(color: AppColors.danger, fontSize: 13))),
            Padding(
              padding: const EdgeInsets.fromLTRB(12, 6, 12, 10),
              child: Row(
                children: [
                  Expanded(
                    child: TextField(
                      controller: _input,
                      minLines: 1,
                      maxLines: 4,
                      maxLength: 2000,
                      buildCounter: (context, {required currentLength, required isFocused, maxLength}) => null,
                      decoration: AppTheme.inputDecoration(hint: tr('Write a message…')),
                    ),
                  ),
                  const SizedBox(width: 8),
                  IconButton.filled(onPressed: _sending ? null : _send, icon: const Icon(Icons.send), tooltip: tr('Send')),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }
}
