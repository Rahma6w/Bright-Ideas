import 'dart:async';

import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../config/app_theme.dart';
import '../screens/notifications_screen.dart';
import '../services/bright_ideas_api.dart';
import '../services/message_stream.dart';
import '../state/session_controller.dart';

/// The bell: how many notifications are unread. The live channel adds to it the moment something happens.
class NotificationBell extends StatefulWidget {
  const NotificationBell({super.key});

  @override
  State<NotificationBell> createState() => _NotificationBellState();
}

class _NotificationBellState extends State<NotificationBell> {
  int _unread = 0;
  StreamSubscription<Map<String, dynamic>>? _subscription;
  Timer? _timer;

  @override
  void initState() {
    super.initState();
    _refresh();
    _timer = Timer.periodic(const Duration(seconds: 60), (_) => _refresh());
    _subscription = context.read<MessageStream>().notifications.listen((item) {
      if (!mounted) return;
      setState(() => _unread++);
      final who = item['actorName'] != null ? '${item['actorName']} ' : '';
      ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text('$who${item['text']}'), duration: const Duration(seconds: 3)));
    });
  }

  Future<void> _refresh() async {
    if (context.read<SessionController>().user == null) return;
    try {
      final count = await context.read<BrightIdeasApi>().notificationCount();
      if (mounted) setState(() => _unread = count);
    } catch (_) {}
  }

  @override
  void dispose() {
    _subscription?.cancel();
    _timer?.cancel();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return IconButton(
      tooltip: 'Notifications',
      icon: Badge(
        isLabelVisible: _unread > 0,
        label: Text(_unread > 99 ? '99+' : '$_unread'),
        child: const Icon(Icons.notifications_none, color: AppColors.heading),
      ),
      onPressed: () async {
        await Navigator.of(context).push(MaterialPageRoute<void>(builder: (_) => const NotificationsScreen()));
        _refresh();
      },
    );
  }
}
