// Bright Ideas — Widget Flutter réutilisable (notification_bell) de l'interface mobile.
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

// Classe _NotificationBellState : gère l'affichage ou la logique associée.
class _NotificationBellState extends State<NotificationBell> {
  int _unread = 0;
  StreamSubscription<Map<String, dynamic>>? _subscription;
  Timer? _timer;

  @override
  // Méthode initState : traite cette action ou construit l'interface.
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

  // Méthode _refresh : traite cette action ou construit l'interface.
  Future<void> _refresh() async {
    if (context.read<SessionController>().user == null) return;
    try {
      final count = await context.read<BrightIdeasApi>().notificationCount();
      if (mounted) setState(() => _unread = count);
    } catch (_) {}
  }

  @override
  // Méthode dispose : traite cette action ou construit l'interface.
  void dispose() {
    _subscription?.cancel();
    _timer?.cancel();
    super.dispose();
  }

  @override
  // Méthode build : traite cette action ou construit l'interface.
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
