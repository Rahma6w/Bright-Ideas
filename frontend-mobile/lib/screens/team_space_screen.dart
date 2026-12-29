// Bright Ideas — Écran Flutter (team_space_screen) de l'application mobile Android.
import 'dart:async';

import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../config/app_theme.dart';
import '../config/strings.dart';
import '../services/api_client.dart';
import '../services/bright_ideas_api.dart';
import '../state/session_controller.dart';
import '../widgets/state_messages.dart';
import 'chat_screen.dart';

/// "Team space": the teams the member belongs to. Open one for its sticky notes, tasks and shared notes.
class TeamSpaceScreen extends StatefulWidget {
  const TeamSpaceScreen({super.key});

  @override
  State<TeamSpaceScreen> createState() => _TeamSpaceScreenState();
}

// Classe _TeamSpaceScreenState : gère l'affichage ou la logique associée.
class _TeamSpaceScreenState extends State<TeamSpaceScreen> {
  List<Map<String, dynamic>>? _teams;
  String? _error;

  @override
  // Méthode initState : traite cette action ou construit l'interface.
  void initState() {
    super.initState();
    _load();
  }

  // Méthode _load : traite cette action ou construit l'interface.
  Future<void> _load() async {
    final api = context.read<BrightIdeasApi>();
    if (!await context.read<SessionController>().ensureSignedIn()) {
      if (mounted) setState(() => _error = tr('Sign in to open your team space'));
      return;
    }
    try {
      final teams = await api.teams();
      if (mounted) setState(() {
        _teams = teams;
        _error = null;
      });
    } on ApiException catch (problem) {
      if (mounted) setState(() => _error = problem.message);
    }
  }

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    final teams = _teams;
    return Scaffold(
      appBar: AppTheme.appBar(title: tr('Team space')),
      body: SafeArea(
        child: _error != null
            ? Padding(padding: const EdgeInsets.all(16), child: ErrorMessage(message: _error!, onRetry: _load))
            : teams == null
                ? const Loading()
                : teams.isEmpty
                    ? Center(
                        child: Padding(
                          padding: const EdgeInsets.all(32),
                          child: Text(
                            tr('No team yet. Open one of your ideas and choose “Build with a team” to start one.'),
                            textAlign: TextAlign.center,
                            style: const TextStyle(color: AppColors.muted),
                          ),
                        ),
                      )
                    : ListView(
                        padding: const EdgeInsets.all(16),
                        children: [
                          for (final team in teams)
                            Card(
                              child: ListTile(
                                leading: const Icon(Icons.groups_outlined),
                                title: Text('${team['title']}', style: const TextStyle(fontWeight: FontWeight.w700)),
                                subtitle: Text('${team['memberCount']} ${tr('members')} · ${team['status'] == 'REALISED' ? tr('Realised') : tr('In progress')}'),
                                trailing: const Icon(Icons.chevron_right),
                                onTap: () => Navigator.of(context).push(MaterialPageRoute<void>(builder: (_) => TeamDetailScreen(postId: '${team['postId']}'))),
                              ),
                            ),
                        ],
                      ),
      ),
    );
  }
}

const _stickyColors = ['#fff0ab', '#ffddee', '#dceefa', '#daefd5', '#ffe1cb', '#e9ddfc'];
Color _hex(String? value) {
  final clean = (value ?? '#fff0ab').replaceFirst('#', '');
  return Color(int.tryParse('FF$clean', radix: 16) ?? 0xFFFFF0AB);
}

/// One team: sticky notes, a three-column task board and one page of shared notes. Refreshes every few seconds.
class TeamDetailScreen extends StatefulWidget {
  const TeamDetailScreen({super.key, required this.postId});

  final String postId;

  @override
  State<TeamDetailScreen> createState() => _TeamDetailScreenState();
}

// Classe _TeamDetailScreenState : gère l'affichage ou la logique associée.
class _TeamDetailScreenState extends State<TeamDetailScreen> {
  Map<String, dynamic>? _space;
  String? _error;
  Timer? _timer;
  bool _typingNotes = false;
  final _notes = TextEditingController();
  Timer? _saveTimer;
  String _taskColumn = 'TODO';

  @override
  // Méthode initState : traite cette action ou construit l'interface.
  void initState() {
    super.initState();
    _load();
    _timer = Timer.periodic(const Duration(seconds: 6), (_) {
      if (!_typingNotes) _load();
    });
  }

  @override
  // Méthode dispose : traite cette action ou construit l'interface.
  void dispose() {
    _timer?.cancel();
    _saveTimer?.cancel();
    _notes.dispose();
    super.dispose();
  }

  List<Map<String, dynamic>> get _items => ((_space?['items'] as List<dynamic>?) ?? const []).cast<Map<String, dynamic>>();

  // Méthode _load : traite cette action ou construit l'interface.
  Future<void> _load() async {
    try {
      final space = await context.read<BrightIdeasApi>().teamSpace(widget.postId);
      if (!mounted) return;
      setState(() {
        _space = space;
        _error = null;
      });
      if (!_typingNotes && _notes.text != '${space['note'] ?? ''}') _notes.text = '${space['note'] ?? ''}';
    } on ApiException catch (problem) {
      if (mounted) setState(() => _error = problem.statusCode == 404 ? tr('This team does not exist, or you are not part of it.') : problem.message);
    }
  }

  // Méthode _tell : traite cette action ou construit l'interface.
  void _tell(Object problem) {
    final message = problem is ApiException ? problem.message : '$problem';
    ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(message)));
  }

  // Méthode _addSticky : traite cette action ou construit l'interface.
  Future<void> _addSticky() async {
    final result = await _askText(title: tr('New sticky note'), withColors: true);
    if (result == null) return;
    final count = _items.where((i) => i['kind'] == 'STICKY').length;
    try {
      await context.read<BrightIdeasApi>().addTeamItem(widget.postId, {
        'kind': 'STICKY', 'text': result.$1, 'color': result.$2, 'x': 20 + (count % 5) * 200, 'y': 20 + (count ~/ 5 % 3) * 160,
      });
      _load();
    } catch (problem) {
      _tell(problem);
    }
  }

  // Méthode _addTask : traite cette action ou construit l'interface.
  Future<void> _addTask() async {
    final result = await _askText(title: tr('New task'));
    if (result == null) return;
    try {
      await context.read<BrightIdeasApi>().addTeamItem(widget.postId, {'kind': 'TASK', 'text': result.$1, 'column': 'TODO'});
      _load();
    } catch (problem) {
      _tell(problem);
    }
  }

  // Méthode _edit : traite cette action ou construit l'interface.
  Future<void> _edit(Map<String, dynamic> item) async {
    final result = await _askText(title: tr('Edit'), initial: '${item['text']}');
    if (result == null) return;
    try {
      await context.read<BrightIdeasApi>().editTeamItem(widget.postId, '${item['itemId']}', {'text': result.$1});
      _load();
    } catch (problem) {
      _tell(problem);
    }
  }

  // Méthode _move : traite cette action ou construit l'interface.
  Future<void> _move(Map<String, dynamic> item, String column) async {
    try {
      await context.read<BrightIdeasApi>().editTeamItem(widget.postId, '${item['itemId']}', {'column': column});
      _load();
    } catch (problem) {
      _tell(problem);
    }
  }

  // Méthode _delete : traite cette action ou construit l'interface.
  Future<void> _delete(Map<String, dynamic> item) async {
    try {
      await context.read<BrightIdeasApi>().deleteTeamItem(widget.postId, '${item['itemId']}');
      _load();
    } catch (problem) {
      _tell(problem);
    }
  }

  // Méthode _notesChanged : traite cette action ou construit l'interface.
  void _notesChanged(String text) {
    _typingNotes = true;
    _saveTimer?.cancel();
    _saveTimer = Timer(const Duration(milliseconds: 900), () async {
      try {
        await context.read<BrightIdeasApi>().saveTeamNote(widget.postId, text);
      } catch (problem) {
        if (mounted) _tell(problem);
      } finally {
        _typingNotes = false;
      }
    });
  }

  // Méthode _markRealised : traite cette action ou construit l'interface.
  Future<void> _markRealised() async {
    try {
      await context.read<BrightIdeasApi>().completeRealisation(widget.postId);
      _load();
    } catch (problem) {
      _tell(problem);
    }
  }

  // Méthode _reopen : traite cette action ou construit l'interface.
  Future<void> _reopen() async {
    try {
      await context.read<BrightIdeasApi>().reopenTeam(widget.postId);
      _load();
    } catch (problem) {
      _tell(problem);
    }
  }

  // Méthode _deleteSpace : traite cette action ou construit l'interface.
  Future<void> _deleteSpace() async {
    final api = context.read<BrightIdeasApi>();
    final navigator = Navigator.of(context);
    final sure = await showDialog<bool>(
      context: context,
      builder: (dialog) => AlertDialog(
        title: Text(tr('Delete team space')),
        content: Text(tr('The whiteboard, tasks and notes are lost. The idea and the team chat stay.')),
        actions: [
          TextButton(onPressed: () => Navigator.of(dialog).pop(false), child: Text(tr('Cancel'))),
          TextButton(onPressed: () => Navigator.of(dialog).pop(true), child: Text(tr('Delete'))),
        ],
      ),
    );
    if (sure != true) return;
    try {
      await api.deleteTeam(widget.postId);
      navigator.pop();
    } catch (problem) {
      _tell(problem);
    }
  }

  // Méthode _askText : traite cette action ou construit l'interface.
  Future<(String, String)?> _askText({required String title, String initial = '', bool withColors = false}) {
    final controller = TextEditingController(text: initial);
    var color = _stickyColors.first;
    return showDialog<(String, String)>(
      context: context,
      builder: (dialogContext) => StatefulBuilder(
        builder: (context, setLocal) => AlertDialog(
          title: Text(title),
          content: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              TextField(controller: controller, autofocus: true, maxLength: 300, maxLines: 3, minLines: 1),
              if (withColors)
                Wrap(
                  spacing: 8,
                  children: [
                    for (final option in _stickyColors)
                      GestureDetector(
                        onTap: () => setLocal(() => color = option),
                        child: Container(
                          width: 28,
                          height: 28,
                          decoration: BoxDecoration(
                            color: _hex(option),
                            shape: BoxShape.circle,
                            border: Border.all(color: color == option ? AppColors.primary : AppColors.borderStrong, width: color == option ? 3 : 1),
                          ),
                        ),
                      ),
                  ],
                ),
            ],
          ),
          actions: [
            TextButton(onPressed: () => Navigator.of(dialogContext).pop(), child: Text(tr('Cancel'))),
            FilledButton(
              onPressed: () {
                final text = controller.text.trim();
                if (text.isNotEmpty) Navigator.of(dialogContext).pop((text, color));
              },
              child: Text(tr('Save')),
            ),
          ],
        ),
      ),
    );
  }

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    final space = _space;
    if (_error != null) {
      return Scaffold(appBar: AppTheme.appBar(title: tr('Team space')), body: Padding(padding: const EdgeInsets.all(16), child: ErrorMessage(message: _error!, onRetry: _load)));
    }
    if (space == null) return Scaffold(appBar: AppTheme.appBar(title: tr('Team space')), body: const Loading());
    final me = context.watch<SessionController>().user;
    final done = space['status'] == 'REALISED';
    final members = ((space['members'] as List<dynamic>?) ?? const []).cast<Map<String, dynamic>>();
    return DefaultTabController(
      length: 3,
      child: Scaffold(
        appBar: AppBar(
          backgroundColor: AppColors.bg,
          foregroundColor: AppColors.heading,
          surfaceTintColor: Colors.transparent,
          elevation: 0,
          title: Text('${space['title']}', style: const TextStyle(fontWeight: FontWeight.w700, fontSize: 17)),
          actions: [
            IconButton(
              tooltip: tr('Team chat'),
              icon: const Icon(Icons.chat_bubble_outline),
              onPressed: () => _openChat('${space['conversationId']}'),
            ),
            if (!done && me != null && me.userId == '${space['ownerId']}')
              TextButton(onPressed: _markRealised, child: Text(tr('Mark as realised'))),
            if (me != null && me.userId == '${space['ownerId']}')
              PopupMenuButton<String>(
                onSelected: (choice) => choice == 'reopen' ? _reopen() : _deleteSpace(),
                itemBuilder: (_) => [
                  if (done) PopupMenuItem(value: 'reopen', child: Text(tr('Reopen'))),
                  PopupMenuItem(value: 'delete', child: Text(tr('Delete team space'))),
                ],
              ),
          ],
          bottom: TabBar(
            labelColor: AppColors.primary,
            tabs: [Tab(text: tr('Whiteboard')), Tab(text: tr('Tasks')), Tab(text: tr('Notes'))],
          ),
        ),
        body: SafeArea(
          child: Column(
            children: [
              Padding(
                padding: const EdgeInsets.fromLTRB(16, 8, 16, 0),
                child: Align(
                  alignment: Alignment.centerLeft,
                  child: Text(
                    '${done ? tr('Realised') : tr('In progress')} · ${members.map((m) => m['name']).join(', ')}',
                    style: const TextStyle(color: AppColors.muted, fontSize: 13),
                  ),
                ),
              ),
              Expanded(child: TabBarView(children: [_whiteboard(), _tasks(), _notesTab()])),
            ],
          ),
        ),
      ),
    );
  }

  // Méthode _openChat : traite cette action ou construit l'interface.
  Future<void> _openChat(String conversationId) async {
    final navigator = Navigator.of(context);
    try {
      final inbox = await context.read<BrightIdeasApi>().conversations();
      final found = inbox.where((c) => '${c['conversationId']}' == conversationId).toList();
      if (found.isNotEmpty) await navigator.push(MaterialPageRoute<void>(builder: (_) => ChatScreen(conversation: found.first)));
    } catch (problem) {
      if (mounted) _tell(problem);
    }
  }

  // Méthode _whiteboard : traite cette action ou construit l'interface.
  Widget _whiteboard() {
    final notes = _items.where((i) => i['kind'] == 'STICKY').toList();
    return Stack(
      children: [
        notes.isEmpty
            ? Center(child: Text(tr('The whiteboard is empty. Add the first sticky note!'), style: const TextStyle(color: AppColors.muted)))
            : GridView.count(
                crossAxisCount: 2,
                padding: const EdgeInsets.all(16),
                mainAxisSpacing: 12,
                crossAxisSpacing: 12,
                children: [
                  for (final note in notes)
                    InkWell(
                      onTap: () => _edit(note),
                      child: Container(
                        padding: const EdgeInsets.all(12),
                        decoration: BoxDecoration(
                          color: _hex('${note['color']}'),
                          borderRadius: BorderRadius.circular(4),
                          boxShadow: const [BoxShadow(color: Color(0x24000000), blurRadius: 8, offset: Offset(0, 4))],
                        ),
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Expanded(child: Text('${note['text']}', overflow: TextOverflow.fade, style: const TextStyle(fontSize: 17, color: Color(0xFF2A1F4D)))),
                            Align(
                              alignment: Alignment.centerRight,
                              child: GestureDetector(onTap: () => _delete(note), child: const Icon(Icons.delete_outline, size: 20, color: Color(0xFF2A1F4D))),
                            ),
                          ],
                        ),
                      ),
                    ),
                ],
              ),
        Positioned(right: 16, bottom: 16, child: FloatingActionButton(onPressed: _addSticky, child: const Icon(Icons.add))),
      ],
    );
  }

  // Méthode _tasks : traite cette action ou construit l'interface.
  Widget _tasks() {
    const columns = [('TODO', 'To do'), ('DOING', 'Doing'), ('DONE', 'Done')];
    final tasks = _items.where((i) => i['kind'] == 'TASK' && i['column'] == _taskColumn).toList();
    final index = columns.indexWhere((c) => c.$1 == _taskColumn);
    return Stack(
      children: [
        Column(
          children: [
            Padding(
              padding: const EdgeInsets.all(12),
              child: SegmentedButton<String>(
                segments: [for (final c in columns) ButtonSegment<String>(value: c.$1, label: Text(tr(c.$2)))],
                selected: {_taskColumn},
                onSelectionChanged: (value) => setState(() => _taskColumn = value.first),
              ),
            ),
            Expanded(
              child: tasks.isEmpty
                  ? Center(child: Text(tr('Nothing here'), style: const TextStyle(color: AppColors.muted)))
                  : ListView(
                      padding: const EdgeInsets.fromLTRB(16, 0, 16, 90),
                      children: [
                        for (final task in tasks)
                          Card(
                            child: ListTile(
                              title: Text('${task['text']}'),
                              onTap: () => _edit(task),
                              trailing: Row(
                                mainAxisSize: MainAxisSize.min,
                                children: [
                                  if (index > 0) IconButton(icon: const Icon(Icons.arrow_back), onPressed: () => _move(task, columns[index - 1].$1)),
                                  if (index < columns.length - 1) IconButton(icon: const Icon(Icons.arrow_forward), onPressed: () => _move(task, columns[index + 1].$1)),
                                  IconButton(icon: const Icon(Icons.delete_outline), onPressed: () => _delete(task)),
                                ],
                              ),
                            ),
                          ),
                      ],
                    ),
            ),
          ],
        ),
        Positioned(right: 16, bottom: 16, child: FloatingActionButton(onPressed: _addTask, child: const Icon(Icons.add))),
      ],
    );
  }

  // Méthode _notesTab : traite cette action ou construit l'interface.
  Widget _notesTab() {
    return Padding(
      padding: const EdgeInsets.all(16),
      child: TextField(
        controller: _notes,
        onChanged: _notesChanged,
        maxLines: null,
        expands: true,
        textAlignVertical: TextAlignVertical.top,
        decoration: InputDecoration(
          hintText: tr('Write the plan, meeting notes, links… everyone in the team sees this page.'),
          border: const OutlineInputBorder(),
        ),
      ),
    );
  }
}
