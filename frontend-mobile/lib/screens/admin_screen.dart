// Bright Ideas — Écran Flutter (admin_screen) de l'application mobile Android.
import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../config/app_theme.dart';
import '../config/strings.dart';
import '../services/api_client.dart';
import '../services/bright_ideas_api.dart';
import '../widgets/state_messages.dart';

/// Staff tools (ADMIN accounts only): members (suspend / reactivate), ideas (hide / restore) and the staff history.
class AdminScreen extends StatelessWidget {
  const AdminScreen({super.key});

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    return DefaultTabController(
      length: 3,
      child: Scaffold(
        appBar: AppBar(
          title: Text(tr('Staff tools'), style: const TextStyle(fontWeight: FontWeight.w700, fontSize: 17)),
          backgroundColor: AppColors.bg,
          foregroundColor: AppColors.heading,
          surfaceTintColor: Colors.transparent,
          bottom: TabBar(tabs: [Tab(text: tr('Members')), Tab(text: tr('Ideas')), Tab(text: tr('History'))]),
        ),
        body: const SafeArea(child: TabBarView(children: [_MembersTab(), _IdeasTab(), _HistoryTab()])),
      ),
    );
  }
}

/// A searchable list. [load] returns a page ({"items": [...]}); [row] builds one line.
class _AdminList extends StatefulWidget {
  const _AdminList({required this.load, required this.row, this.searchable = true});

  final Future<Map<String, dynamic>> Function(BuildContext context, String query) load;
  final Widget Function(BuildContext context, Map<String, dynamic> item, VoidCallback reload) row;
  final bool searchable;

  @override
  State<_AdminList> createState() => _AdminListState();
}

// Classe _AdminListState : gère l'affichage ou la logique associée.
class _AdminListState extends State<_AdminList> {
  final _search = TextEditingController();
  List<Map<String, dynamic>>? _items;
  String? _error;

  @override
  // Méthode initState : traite cette action ou construit l'interface.
  void initState() {
    super.initState();
    _reload();
  }

  @override
  // Méthode dispose : traite cette action ou construit l'interface.
  void dispose() {
    _search.dispose();
    super.dispose();
  }

  // Méthode _reload : traite cette action ou construit l'interface.
  Future<void> _reload() async {
    try {
      final page = await widget.load(context, _search.text);
      if (mounted) setState(() {
        _items = (page['items'] as List<dynamic>).cast<Map<String, dynamic>>();
        _error = null;
      });
    } on ApiException catch (problem) {
      if (mounted) setState(() => _error = problem.message);
    }
  }

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    final items = _items;
    return Column(
      children: [
        if (widget.searchable)
          Padding(
            padding: const EdgeInsets.all(12),
            child: TextField(
              controller: _search,
              onSubmitted: (_) => _reload(),
              textInputAction: TextInputAction.search,
              decoration: AppTheme.inputDecoration(hint: tr('Search'), prefix: const Icon(Icons.search)),
            ),
          ),
        Expanded(
          child: _error != null && items == null
              ? Padding(padding: const EdgeInsets.all(16), child: ErrorMessage(message: _error!, onRetry: _reload))
              : items == null
                  ? const Loading()
                  : items.isEmpty
                      ? Center(child: Text(tr('Nothing found.'), style: const TextStyle(color: AppColors.muted)))
                      : ListView.separated(
                          itemCount: items.length,
                          separatorBuilder: (_, __) => const Divider(height: 1, color: AppColors.border),
                          itemBuilder: (context, index) => widget.row(context, items[index], _reload),
                        ),
        ),
      ],
    );
  }
}

// Méthode _run : traite cette action ou construit l'interface.
Future<void> _run(BuildContext context, Future<void> Function() action, VoidCallback reload) async {
  final messenger = ScaffoldMessenger.of(context);
  try {
    await action();
    reload();
  } on ApiException catch (problem) {
    messenger.showSnackBar(SnackBar(content: Text(problem.message)));
  }
}

// Classe _MembersTab : gère l'affichage ou la logique associée.
class _MembersTab extends StatelessWidget {
  const _MembersTab();

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    return _AdminList(
      load: (context, query) => context.read<BrightIdeasApi>().adminUsers(query),
      row: (context, user, reload) {
        final api = context.read<BrightIdeasApi>();
        final active = user['status'] == 'ACTIVE';
        final isAdmin = user['role'] == 'ADMIN';
        return ListTile(
          title: Text('${user['name']}  @${user['username']}', style: const TextStyle(fontWeight: FontWeight.w700)),
          subtitle: Text('${user['email']} · ${active ? 'Active' : tr('Suspended')}'),
          trailing: isAdmin
              ? null
              : TextButton(
                  onPressed: () => _run(context, () => active ? api.suspendUser('${user['userId']}') : api.reactivateUser('${user['userId']}'), reload),
                  child: Text(active ? tr('Suspend') : tr('Reactivate')),
                ),
        );
      },
    );
  }
}

// Classe _IdeasTab : gère l'affichage ou la logique associée.
class _IdeasTab extends StatelessWidget {
  const _IdeasTab();

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    return _AdminList(
      load: (context, query) => context.read<BrightIdeasApi>().adminPosts(query),
      row: (context, post, reload) {
        final api = context.read<BrightIdeasApi>();
        final visible = post['status'] == 'ACTIVE';
        return ListTile(
          title: Text('${post['title']}', maxLines: 1, overflow: TextOverflow.ellipsis, style: const TextStyle(fontWeight: FontWeight.w700)),
          subtitle: Text('${post['authorName']} · ${visible ? tr('Published') : tr('Hidden')}'),
          trailing: TextButton(
            onPressed: () => _run(context, () => visible ? api.hidePost('${post['postId']}') : api.restorePost('${post['postId']}'), reload),
            child: Text(visible ? tr('Hide') : tr('Restore')),
          ),
        );
      },
    );
  }
}

// Classe _HistoryTab : gère l'affichage ou la logique associée.
class _HistoryTab extends StatelessWidget {
  const _HistoryTab();

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    return _AdminList(
      searchable: false,
      load: (context, query) => context.read<BrightIdeasApi>().adminHistory(),
      row: (context, action, reload) => ListTile(
        title: Text('${action['summary']}'),
        subtitle: Text('${action['adminName']} · ${'${action['createdAt']}'.split('T').first}'),
      ),
    );
  }
}
