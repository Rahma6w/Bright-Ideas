import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../models/conversation.dart';
import '../services/messaging_api.dart';
import '../state/auth_controller.dart';
import '../state/inbox_controller.dart';
import '../theme/app_theme.dart';
import '../utils/format.dart';
import '../widgets/user_avatar.dart';
import 'chat_screen.dart';
import 'new_chat_screen.dart';

/// The signed-in home: the inbox. Refreshes itself while the app is in the foreground.
class HomeScreen extends StatefulWidget {
  const HomeScreen({super.key});

  @override
  State<HomeScreen> createState() => _HomeScreenState();
}

class _HomeScreenState extends State<HomeScreen> with WidgetsBindingObserver {
  late final InboxController _inbox;

  @override
  void initState() {
    super.initState();
    _inbox = InboxController(context.read<MessagingApi>())..startPolling();
    WidgetsBinding.instance.addObserver(this);
  }

  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    if (state == AppLifecycleState.resumed) {
      _inbox.startPolling();
    } else if (state == AppLifecycleState.paused) {
      _inbox.stopPolling();
    }
  }

  @override
  void dispose() {
    WidgetsBinding.instance.removeObserver(this);
    _inbox.dispose();
    super.dispose();
  }

  Future<void> _open(Conversation conversation) async {
    await Navigator.of(context).push(MaterialPageRoute<void>(builder: (_) => ChatScreen(conversation: conversation, inbox: _inbox)));
    _inbox.refresh();
  }

  @override
  Widget build(BuildContext context) {
    final me = context.watch<AuthController>().user;
    return ChangeNotifierProvider<InboxController>.value(
      value: _inbox,
      child: Scaffold(
        appBar: AppBar(
          title: const Text('Messages', style: TextStyle(fontWeight: FontWeight.bold)),
          actions: [
            if (me != null) Padding(padding: const EdgeInsets.only(right: 4), child: Center(child: Text('@${me.username}', style: const TextStyle(color: AppColors.muted, fontSize: 13)))),
            IconButton(tooltip: 'Sign out', icon: const Icon(Icons.logout), onPressed: () => context.read<AuthController>().signOut()),
          ],
        ),
        floatingActionButton: FloatingActionButton.extended(
          onPressed: () => Navigator.of(context).push(MaterialPageRoute<void>(builder: (_) => NewChatScreen(inbox: _inbox))),
          icon: const Icon(Icons.edit_outlined),
          label: const Text('New message'),
          backgroundColor: AppColors.primary,
          foregroundColor: Colors.white,
        ),
        body: Consumer<InboxController>(
          builder: (context, inbox, _) {
            final list = inbox.conversations;
            if (list == null && inbox.error != null) {
              return _Centered(message: inbox.error!, action: TextButton(onPressed: inbox.refresh, child: const Text('Try again')));
            }
            if (list == null) return const Center(child: CircularProgressIndicator());
            if (list.isEmpty) {
              return const _Centered(message: 'No conversations yet. Tap “New message” to say hello.');
            }
            return RefreshIndicator(
              onRefresh: inbox.refresh,
              child: ListView.separated(
                padding: const EdgeInsets.only(bottom: 88),
                itemCount: list.length,
                separatorBuilder: (_, __) => const Divider(height: 1),
                itemBuilder: (_, index) => _ConversationTile(conversation: list[index], onTap: () => _open(list[index])),
              ),
            );
          },
        ),
      ),
    );
  }
}

class _ConversationTile extends StatelessWidget {
  final Conversation conversation;
  final VoidCallback onTap;
  const _ConversationTile({required this.conversation, required this.onTap});

  @override
  Widget build(BuildContext context) {
    final unread = conversation.unreadCount;
    return ListTile(
      tileColor: AppColors.surface,
      onTap: onTap,
      leading: UserAvatar(user: conversation.other, size: 44),
      title: Text(conversation.other.name, maxLines: 1, overflow: TextOverflow.ellipsis, style: const TextStyle(fontWeight: FontWeight.bold, color: AppColors.heading)),
      subtitle: Text(
        conversation.lastMessage.isEmpty ? 'No messages yet' : conversation.lastMessage,
        maxLines: 1,
        overflow: TextOverflow.ellipsis,
        style: TextStyle(color: unread > 0 ? AppColors.heading : AppColors.muted, fontWeight: unread > 0 ? FontWeight.bold : FontWeight.normal),
      ),
      trailing: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        crossAxisAlignment: CrossAxisAlignment.end,
        children: [
          if (conversation.lastMessage.isNotEmpty) Text(formatRelativeTime(conversation.lastMessageAt), style: const TextStyle(color: AppColors.muted, fontSize: 11)),
          if (unread > 0) ...[
            const SizedBox(height: 4),
            Container(
              padding: const EdgeInsets.symmetric(horizontal: 7, vertical: 2),
              decoration: BoxDecoration(color: AppColors.primary, borderRadius: BorderRadius.circular(999)),
              child: Text('$unread', style: const TextStyle(color: Colors.white, fontSize: 11, fontWeight: FontWeight.bold)),
            ),
          ],
        ],
      ),
    );
  }
}

class _Centered extends StatelessWidget {
  final String message;
  final Widget? action;
  const _Centered({required this.message, this.action});

  @override
  Widget build(BuildContext context) {
    return Center(
      child: Padding(
        padding: const EdgeInsets.all(32),
        child: Column(mainAxisSize: MainAxisSize.min, children: [
          Text(message, textAlign: TextAlign.center, style: const TextStyle(color: AppColors.muted)),
          if (action != null) action!,
        ]),
      ),
    );
  }
}
