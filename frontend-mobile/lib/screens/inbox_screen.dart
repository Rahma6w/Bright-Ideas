// Bright Ideas — Écran Flutter (inbox_screen) de l'application mobile Android.
import 'dart:async';

import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../config/app_theme.dart';
import '../config/strings.dart';
import '../services/api_client.dart';
import '../services/bright_ideas_api.dart';
import '../services/message_stream.dart';
import '../state/session_controller.dart';
import '../utils/format.dart';
import '../widgets/avatar.dart';
import '../widgets/state_messages.dart';
import 'chat_screen.dart';
import 'login_screen.dart';
import 'new_chat_screen.dart';

/// The "Chat" tab: your private and group conversations, newest first. New messages arrive in real time.
class InboxScreen extends StatefulWidget {
  const InboxScreen({super.key});

  @override
  State<InboxScreen> createState() => _InboxScreenState();
}

// Classe _InboxScreenState : gère l'affichage ou la logique associée.
class _InboxScreenState extends State<InboxScreen> {
  List<Map<String, dynamic>>? _conversations;
  String? _error;
  StreamSubscription<Map<String, dynamic>>? _live;
  Timer? _safetyNet;
  String? _loadedFor;

  @override
  // Méthode initState : traite cette action ou construit l'interface.
  void initState() {
    super.initState();
    _live = context.read<MessageStream>().messages.listen((_) => _load());
    _safetyNet = Timer.periodic(const Duration(seconds: 30), (_) => _load());
  }

  @override
  // Méthode dispose : traite cette action ou construit l'interface.
  void dispose() {
    _live?.cancel();
    _safetyNet?.cancel();
    super.dispose();
  }

  // Méthode _load : traite cette action ou construit l'interface.
  Future<void> _load() async {
    final userId = context.read<SessionController>().user?.userId;
    if (userId == null || !mounted) return;
    try {
      final list = await context.read<BrightIdeasApi>().conversations();
      if (mounted) setState(() {
        _conversations = list;
        _error = null;
      });
    } on ApiException catch (problem) {
      if (mounted) setState(() => _error = problem.message);
    }
  }

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    final session = context.watch<SessionController>();
    final user = session.user;
    if (user == null) {
      return SafeArea(
        child: Padding(
          padding: const EdgeInsets.all(24),
          child: Column(
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              Text(tr('Sign in to read your messages'), style: const TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700, fontSize: 20)),
              const SizedBox(height: 16),
              FilledButton(onPressed: () => Navigator.of(context).push(MaterialPageRoute<void>(builder: (_) => const LoginScreen())), child: Text(tr('Sign in'))),
            ],
          ),
        ),
      );
    }
    if (_loadedFor != user.userId) {
      _loadedFor = user.userId;
      WidgetsBinding.instance.addPostFrameCallback((_) => _load());
    }
    final list = _conversations;
    return SafeArea(
      child: Column(
        children: [
          Padding(
            padding: const EdgeInsets.fromLTRB(20, 16, 12, 8),
            child: Row(
              children: [
                Expanded(child: Text(tr('Messages'), style: const TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700, fontSize: 24))),
                IconButton(tooltip: tr('New group'), icon: const Icon(Icons.group_add_outlined), onPressed: () => _compose(group: true)),
                IconButton(tooltip: tr('New message'), icon: const Icon(Icons.edit_outlined), onPressed: () => _compose(group: false)),
              ],
            ),
          ),
          Expanded(
            child: _error != null && list == null
                ? Padding(padding: const EdgeInsets.all(16), child: ErrorMessage(message: _error!, onRetry: _load))
                : list == null
                    ? const Loading()
                    : list.isEmpty
                        ? Padding(padding: const EdgeInsets.all(16), child: EmptyMessage(title: tr('Messages'), text: tr('No conversations yet.')))
                        : RefreshIndicator(
                            onRefresh: _load,
                            child: ListView.separated(
                              itemCount: list.length,
                              separatorBuilder: (_, __) => const Divider(height: 1, color: AppColors.border),
                              itemBuilder: (context, index) => _tile(list[index]),
                            ),
                          ),
          ),
        ],
      ),
    );
  }

  // Méthode _tile : traite cette action ou construit l'interface.
  Widget _tile(Map<String, dynamic> conversation) {
    final isGroup = conversation['group'] == true;
    final other = (conversation['other'] as Map<String, dynamic>?) ?? const <String, dynamic>{};
    final name = isGroup ? '${conversation['title']}' : '${other['name'] ?? ''}';
    final unread = (conversation['unreadCount'] as num?)?.toInt() ?? 0;
    final last = '${conversation['lastMessage'] ?? ''}';
    return ListTile(
      leading: Avatar(name: name, url: isGroup ? null : other['avatarUrl'] as String?, size: 44),
      title: Text(name, style: const TextStyle(fontWeight: FontWeight.w700, color: AppColors.heading)),
      subtitle: Text(last.isEmpty ? tr('No messages yet') : last, maxLines: 1, overflow: TextOverflow.ellipsis,
          style: TextStyle(color: unread > 0 ? AppColors.heading : AppColors.muted, fontWeight: unread > 0 ? FontWeight.w700 : FontWeight.w400)),
      trailing: unread > 0
          ? CircleAvatar(radius: 11, backgroundColor: AppColors.primary, child: Text('$unread', style: const TextStyle(color: Colors.white, fontSize: 12)))
          : null,
      onTap: () async {
        await Navigator.of(context).push(MaterialPageRoute<void>(builder: (_) => ChatScreen(conversation: conversation)));
        _load();
      },
    );
  }

  // Méthode _compose : traite cette action ou construit l'interface.
  Future<void> _compose({required bool group}) async {
    final opened = await Navigator.of(context).push<Map<String, dynamic>>(MaterialPageRoute<Map<String, dynamic>>(builder: (_) => NewChatScreen(group: group)));
    if (opened == null || !mounted) return;
    await Navigator.of(context).push(MaterialPageRoute<void>(builder: (_) => ChatScreen(conversation: opened)));
    _load();
  }
}
