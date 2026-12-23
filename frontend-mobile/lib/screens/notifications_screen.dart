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
import 'team_space_screen.dart';

/// Likes, replies, gifts, team invitations and staff decisions, newest first. New ones appear live.
class NotificationsScreen extends StatefulWidget {
  const NotificationsScreen({super.key});

  @override
  State<NotificationsScreen> createState() => _NotificationsScreenState();
}

class _NotificationsScreenState extends State<NotificationsScreen> {
  List<Map<String, dynamic>>? _items;
  String? _error;
  StreamSubscription<Map<String, dynamic>>? _subscription;

  static const _icons = {'LIKE': '🔥', 'COMMENT': '💬', 'GIFT': '🎁', 'TEAM': '🤝', 'BADGE': '🏅', 'MODERATION': '🛡️'};

  @override
  void initState() {
    super.initState();
    _load();
    _subscription = context.read<MessageStream>().notifications.listen((_) {
      if (mounted) _load();
    });
  }

  @override
  void dispose() {
    _subscription?.cancel();
    super.dispose();
  }

  Future<void> _load() async {
    final api = context.read<BrightIdeasApi>();
    if (!await context.read<SessionController>().ensureSignedIn()) {
      if (mounted) setState(() => _error = tr('Sign in to see your notifications.'));
      return;
    }
    try {
      final items = await api.notifications();
      if (mounted) setState(() {
        _items = items;
        _error = null;
      });
    } on ApiException catch (problem) {
      if (mounted) setState(() => _error = problem.message);
    }
  }

  Future<void> _readAll() async {
    await context.read<BrightIdeasApi>().markAllNotificationsRead();
    _load();
  }

  Future<void> _readOne(Map<String, dynamic> item) async {
    if (item['read'] == true) return;
    await context.read<BrightIdeasApi>().markNotificationRead('${item['notificationId']}');
    _load();
  }

  @override
  Widget build(BuildContext context) {
    final items = _items;
    return Scaffold(
      appBar: AppTheme.appBar(
        title: tr('Notifications'),
        actions: [if (items != null && items.any((i) => i['read'] != true)) TextButton(onPressed: _readAll, child: Text(tr('Mark all as read')))],
      ),
      body: SafeArea(
        child: _error != null
            ? Padding(padding: const EdgeInsets.all(16), child: ErrorMessage(message: _error!, onRetry: _load))
            : items == null
                ? const Loading()
                : items.isEmpty
                    ? Center(child: Text(tr('Nothing yet'), style: const TextStyle(color: AppColors.muted)))
                    : ListView(
                        children: [
                          for (final item in items)
                            ListTile(
                              tileColor: item['read'] == true ? null : AppColors.banner,
                              leading: Text(_icons['${item['type']}'] ?? '🔔', style: const TextStyle(fontSize: 22)),
                              title: Text('${item['actorName'] != null ? '${item['actorName']} ' : ''}${item['text']}'),
                              subtitle: Text('${DateTime.tryParse('${item['createdAt']}')?.toLocal().toString().substring(0, 16) ?? ''}'),
                              trailing: item['type'] == 'TEAM' && item['postId'] != null ? const Icon(Icons.chevron_right) : null,
                              onTap: () async {
                                await _readOne(item);
                                if (item['type'] == 'TEAM' && item['postId'] != null && context.mounted) {
                                  Navigator.of(context).push(MaterialPageRoute<void>(builder: (_) => TeamDetailScreen(postId: '${item['postId']}')));
                                }
                              },
                            ),
                        ],
                      ),
      ),
    );
  }
}
