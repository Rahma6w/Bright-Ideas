import 'dart:async';

import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../models/member.dart';
import '../services/api_client.dart';
import '../services/messaging_api.dart';
import '../state/inbox_controller.dart';
import '../theme/app_theme.dart';
import '../widgets/error_banner.dart';
import '../widgets/user_avatar.dart';
import 'chat_screen.dart';

/// Search members by name or username, then open (or create) the conversation with one of them.
class NewChatScreen extends StatefulWidget {
  final InboxController inbox;
  const NewChatScreen({super.key, required this.inbox});

  @override
  State<NewChatScreen> createState() => _NewChatScreenState();
}

class _NewChatScreenState extends State<NewChatScreen> {
  final _search = TextEditingController();
  Timer? _debounce;
  List<Member>? _people;
  String? _error;
  int _requestId = 0;

  @override
  void initState() {
    super.initState();
    _load('');
  }

  @override
  void dispose() {
    _debounce?.cancel();
    _search.dispose();
    super.dispose();
  }

  void _onChanged(String text) {
    _debounce?.cancel();
    _debounce = Timer(const Duration(milliseconds: 300), () => _load(text));
  }

  Future<void> _load(String text) async {
    final id = ++_requestId; // an older, slower answer must not replace a newer one
    try {
      final people = await context.read<MessagingApi>().contacts(text);
      if (!mounted || id != _requestId) return;
      setState(() {
        _people = people;
        _error = null;
      });
    } on ApiException catch (problem) {
      if (mounted && id == _requestId) setState(() => _error = problem.message);
    }
  }

  Future<void> _choose(Member person) async {
    final api = context.read<MessagingApi>();
    final navigator = Navigator.of(context);
    try {
      final conversation = await api.open(person.userId);
      widget.inbox.upsert(conversation);
      navigator.pushReplacement(MaterialPageRoute<void>(builder: (_) => ChatScreen(conversation: conversation, inbox: widget.inbox)));
    } on ApiException catch (problem) {
      if (mounted) setState(() => _error = problem.message);
    }
  }

  @override
  Widget build(BuildContext context) {
    final people = _people;
    return Scaffold(
      appBar: AppBar(title: const Text('New message')),
      body: Column(
        children: [
          Padding(
            padding: const EdgeInsets.all(16),
            child: TextField(
              controller: _search,
              autofocus: true,
              onChanged: _onChanged,
              decoration: const InputDecoration(hintText: 'Search by name or username', prefixIcon: Icon(Icons.search)),
            ),
          ),
          if (_error != null) Padding(padding: const EdgeInsets.fromLTRB(16, 0, 16, 12), child: ErrorBanner(_error!)),
          Expanded(
            child: people == null
                ? const Center(child: CircularProgressIndicator())
                : people.isEmpty
                    ? const Center(child: Text('No member found.', style: TextStyle(color: AppColors.muted)))
                    : ListView.separated(
                        itemCount: people.length,
                        separatorBuilder: (_, __) => const Divider(height: 1),
                        itemBuilder: (_, index) {
                          final person = people[index];
                          return ListTile(
                            tileColor: AppColors.surface,
                            leading: UserAvatar(user: person),
                            title: Text(person.name, style: const TextStyle(fontWeight: FontWeight.bold, color: AppColors.heading)),
                            subtitle: Text('@${person.username}'),
                            onTap: () => _choose(person),
                          );
                        },
                      ),
          ),
        ],
      ),
    );
  }
}
