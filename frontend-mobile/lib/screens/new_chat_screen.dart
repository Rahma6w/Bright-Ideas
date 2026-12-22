import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../config/app_theme.dart';
import '../config/strings.dart';
import '../services/api_client.dart';
import '../services/bright_ideas_api.dart';
import '../widgets/avatar.dart';

/// Pick who to write to. With [group] you tick several members and name the group. Pops with the conversation.
class NewChatScreen extends StatefulWidget {
  const NewChatScreen({super.key, required this.group, this.teamPostId});
  final bool group;

  /// When set, the members you pick become the team of this idea ("realise an idea") instead of a plain group.
  final String? teamPostId;

  @override
  State<NewChatScreen> createState() => _NewChatScreenState();
}

class _NewChatScreenState extends State<NewChatScreen> {
  final _search = TextEditingController();
  final _title = TextEditingController();
  List<Map<String, dynamic>> _people = const [];
  final Map<String, Map<String, dynamic>> _chosen = {};
  String? _error;
  bool _busy = false;

  @override
  void initState() {
    super.initState();
    _find('');
  }

  @override
  void dispose() {
    _search.dispose();
    _title.dispose();
    super.dispose();
  }

  Future<void> _find(String text) async {
    try {
      final list = await context.read<BrightIdeasApi>().contacts(text);
      if (mounted) setState(() => _people = list);
    } on ApiException catch (problem) {
      if (mounted) setState(() => _error = problem.message);
    }
  }

  Future<void> _open(String userId) async {
    final navigator = Navigator.of(context);
    try {
      navigator.pop(await context.read<BrightIdeasApi>().openConversation(userId));
    } on ApiException catch (problem) {
      setState(() => _error = problem.message);
    }
  }

  Future<void> _createGroup() async {
    final navigator = Navigator.of(context);
    final api = context.read<BrightIdeasApi>();
    setState(() => _busy = true);
    try {
      if (widget.teamPostId != null) {
        final team = await api.startRealisation(widget.teamPostId!, _chosen.keys.toList());
        final all = await api.conversations();
        navigator.pop(all.firstWhere((c) => c['conversationId'] == team['conversationId']));
        return;
      }
      navigator.pop(await api.createGroup(_title.text.trim(), _chosen.keys.toList()));
    } on ApiException catch (problem) {
      setState(() {
        _error = problem.errors['title'] ?? problem.errors['memberIds'] ?? problem.message;
        _busy = false;
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppTheme.appBar(title: widget.teamPostId != null ? tr('Build with a team') : widget.group ? tr('New group') : tr('New message')),
      body: SafeArea(
        child: Column(
          children: [
            Padding(
              padding: const EdgeInsets.all(16),
              child: Column(
                children: [
                  if (widget.group && widget.teamPostId == null) ...[
                    TextField(controller: _title, maxLength: 60, onChanged: (_) => setState(() {}), decoration: AppTheme.inputDecoration(hint: tr('Group name'))),
                    const SizedBox(height: 8),
                  ],
                  TextField(controller: _search, onChanged: _find, decoration: AppTheme.inputDecoration(hint: tr('Search by name or username'), prefix: const Icon(Icons.search))),
                  if (_error != null) Padding(padding: const EdgeInsets.only(top: 8), child: Text(_error!, style: const TextStyle(color: AppColors.danger))),
                ],
              ),
            ),
            Expanded(
              child: ListView(
                children: [
                  for (final person in _people)
                    ListTile(
                      leading: Avatar(name: '${person['name']}', url: person['avatarUrl'] as String?, size: 40),
                      title: Text('${person['name']}'),
                      subtitle: Text('@${person['username']}'),
                      trailing: widget.group ? Checkbox(value: _chosen.containsKey(person['userId']), onChanged: (_) => _toggle(person)) : null,
                      onTap: () => widget.group ? _toggle(person) : _open('${person['userId']}'),
                    ),
                ],
              ),
            ),
            if (widget.group)
              Padding(
                padding: const EdgeInsets.all(16),
                child: FilledButton(
                  onPressed: _busy || _chosen.length < (widget.teamPostId != null ? 1 : 2) || (widget.teamPostId == null && _title.text.trim().isEmpty) ? null : _createGroup,
                  child: Text(widget.teamPostId != null ? tr('Start the team') : _chosen.length < 2 ? tr('Pick at least two members.') : tr('Create group')),
                ),
              ),
          ],
        ),
      ),
    );
  }

  void _toggle(Map<String, dynamic> person) {
    final id = '${person['userId']}';
    setState(() => _chosen.containsKey(id) ? _chosen.remove(id) : _chosen[id] = person);
  }
}
