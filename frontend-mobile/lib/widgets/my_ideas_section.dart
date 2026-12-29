// Bright Ideas — Widget Flutter réutilisable (my_ideas_section) de l'interface mobile.
import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../config/app_theme.dart';
import '../config/strings.dart';
import '../models/post.dart';
import '../screens/chat_screen.dart';
import '../screens/idea_form_screen.dart';
import '../screens/new_chat_screen.dart';
import '../services/api_client.dart';
import '../services/bright_ideas_api.dart';
import 'state_messages.dart';

/// "My ideas" lives in the profile: your drafts and published ideas, each with Edit and Delete.
class MyIdeasSection extends StatefulWidget {
  const MyIdeasSection({super.key});

  @override
  State<MyIdeasSection> createState() => _MyIdeasSectionState();
}

// Classe _MyIdeasSectionState : gère l'affichage ou la logique associée.
class _MyIdeasSectionState extends State<MyIdeasSection> {
  List<Post>? _posts;
  String? _error;

  @override
  // Méthode initState : traite cette action ou construit l'interface.
  void initState() {
    super.initState();
    _load();
  }

  // Méthode _load : traite cette action ou construit l'interface.
  Future<void> _load() async {
    try {
      final list = await context.read<BrightIdeasApi>().myPosts();
      if (mounted) setState(() {
        _posts = list;
        _error = null;
      });
    } on ApiException catch (problem) {
      if (mounted) setState(() => _error = problem.message);
    }
  }

  // Méthode _edit : traite cette action ou construit l'interface.
  Future<void> _edit(Post post) async {
    final changed = await Navigator.of(context).push<bool>(MaterialPageRoute<bool>(builder: (_) => IdeaFormScreen(post: post)));
    if (changed == true) _load();
  }

  /// "Realise an idea": pick a team (a group conversation is created), or open the team you already have.
  Future<void> _team(Post post) async {
    final api = context.read<BrightIdeasApi>();
    final navigator = Navigator.of(context);
    try {
      final existing = await api.realisation(post.postId);
      Map<String, dynamic>? conversation;
      if (existing == null) {
        conversation = await navigator.push<Map<String, dynamic>>(
          MaterialPageRoute<Map<String, dynamic>>(builder: (_) => NewChatScreen(group: true, teamPostId: post.postId)),
        );
      } else {
        final all = await api.conversations();
        for (final item in all) {
          if (item['conversationId'] == existing['conversationId']) conversation = item;
        }
        if (existing['status'] == 'IN_PROGRESS' && mounted) {
          final done = await showDialog<bool>(
            context: context,
            builder: (dialog) => AlertDialog(
              title: Text(post.title),
              actions: [
                TextButton(onPressed: () => Navigator.of(dialog).pop(false), child: Text(tr('Team chat'))),
                TextButton(onPressed: () => Navigator.of(dialog).pop(true), child: Text(tr('Mark as realised'))),
              ],
            ),
          );
          if (done == true) {
            await api.completeRealisation(post.postId);
            return;
          }
        }
      }
      if (conversation != null && mounted) {
        navigator.push(MaterialPageRoute<void>(builder: (_) => ChatScreen(conversation: conversation!)));
      }
    } on ApiException catch (problem) {
      if (mounted) ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(problem.message)));
    }
  }

  // Méthode _delete : traite cette action ou construit l'interface.
  Future<void> _delete(Post post) async {
    final api = context.read<BrightIdeasApi>();
    final sure = await showDialog<bool>(
      context: context,
      builder: (dialog) => AlertDialog(
        title: Text(tr('Delete this idea?')),
        content: Text(tr('This cannot be undone.')),
        actions: [
          TextButton(onPressed: () => Navigator.of(dialog).pop(false), child: Text(tr('Cancel'))),
          TextButton(onPressed: () => Navigator.of(dialog).pop(true), child: Text(tr('Delete'))),
        ],
      ),
    );
    if (sure != true) return;
    try {
      await api.deletePost(post.postId);
      _load();
    } on ApiException catch (problem) {
      if (mounted) ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(problem.message)));
    }
  }

  // Méthode _status : traite cette action ou construit l'interface.
  String _status(Post post) {
    if (post.status == 'DRAFT') return tr('Draft');
    if (post.status == 'HIDDEN') return tr('Hidden by staff');
    return tr('Published');
  }

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    final posts = _posts;
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(tr('My ideas'), style: const TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700, fontSize: 18)),
        const SizedBox(height: 8),
        if (_error != null && posts == null)
          ErrorMessage(message: _error!, onRetry: _load)
        else if (posts == null)
          const Loading()
        else if (posts.isEmpty)
          Text(tr('No ideas yet. Your drafts and published ideas appear here.'), style: const TextStyle(color: AppColors.muted))
        else
          for (final post in posts)
            Card(
              margin: const EdgeInsets.only(bottom: 8),
              elevation: 0,
              color: AppColors.surface,
              shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12), side: const BorderSide(color: AppColors.border)),
              child: ListTile(
                title: Text(post.title, maxLines: 1, overflow: TextOverflow.ellipsis, style: const TextStyle(fontWeight: FontWeight.w700)),
                subtitle: Text(_status(post)),
                trailing: PopupMenuButton<String>(
                  onSelected: (value) => value == 'edit' ? _edit(post) : value == 'team' ? _team(post) : _delete(post),
                  itemBuilder: (_) => [
                    PopupMenuItem<String>(value: 'edit', enabled: post.status != 'HIDDEN', child: Text(tr('Edit'))),
                    if (post.status == 'ACTIVE') PopupMenuItem<String>(value: 'team', child: Text(tr('Build with a team'))),
                    PopupMenuItem<String>(value: 'delete', child: Text(tr('Delete'))),
                  ],
                ),
              ),
            ),
      ],
    );
  }
}
