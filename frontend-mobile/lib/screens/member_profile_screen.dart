// Bright Ideas — Écran Flutter (member_profile_screen) de l'application mobile Android.
import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../config/app_theme.dart';
import '../config/strings.dart';
import '../models/post.dart';
import '../services/api_client.dart';
import '../services/bright_ideas_api.dart';
import '../state/session_controller.dart';
import '../widgets/avatar.dart';
import '../widgets/mural_art.dart';
import '../widgets/profile_stats.dart';
import '../widgets/report_sheet.dart';
import '../widgets/state_messages.dart';
import '../widgets/workbench_section.dart';
import 'chat_screen.dart';
import 'post_detail_screen.dart';

/// Another member's public profile: who they are, their badges, workbench and published ideas. You can write to them or report them.
class MemberProfileScreen extends StatefulWidget {
  const MemberProfileScreen({super.key, required this.userId});
  final String userId;

  @override
  State<MemberProfileScreen> createState() => _MemberProfileScreenState();
}

// Classe _MemberProfileScreenState : gère l'affichage ou la logique associée.
class _MemberProfileScreenState extends State<MemberProfileScreen> {
  Map<String, dynamic>? _profile;
  List<Post> _posts = const [];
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
    try {
      final profile = await api.profile(widget.userId);
      final posts = await api.userPosts(widget.userId);
      if (mounted) setState(() {
        _profile = profile;
        _posts = posts;
        _error = null;
      });
    } on ApiException catch (problem) {
      if (mounted) setState(() => _error = problem.message);
    }
  }

  // Méthode _write : traite cette action ou construit l'interface.
  Future<void> _write() async {
    final session = context.read<SessionController>();
    final api = context.read<BrightIdeasApi>();
    final navigator = Navigator.of(context);
    if (!await session.ensureSignedIn()) return;
    try {
      final conversation = await api.openConversation(widget.userId);
      navigator.push(MaterialPageRoute<void>(builder: (_) => ChatScreen(conversation: conversation)));
    } on ApiException catch (problem) {
      if (mounted) ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(problem.message)));
    }
  }

  // Méthode _report : traite cette action ou construit l'interface.
  Future<void> _report() async {
    if (await context.read<SessionController>().ensureSignedIn() && mounted) {
      showReportSheet(context, isProfile: true, targetId: widget.userId);
    }
  }

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    final profile = _profile;
    final me = context.watch<SessionController>().user?.userId;
    final own = me == widget.userId;
    return Scaffold(
      appBar: AppTheme.appBar(
        title: profile == null ? null : '${profile['name']}',
        actions: [if (!own) IconButton(tooltip: tr('Report profile'), icon: const Icon(Icons.flag_outlined), onPressed: _report)],
      ),
      body: SafeArea(
        child: profile == null
            ? (_error != null ? Padding(padding: const EdgeInsets.all(16), child: ErrorMessage(message: _error!, onRetry: _load)) : const Loading())
            : ListView(
                padding: const EdgeInsets.all(20),
                children: [
                  MuralHeader(
                    child: Column(
                      children: [
                        Avatar(name: '${profile['name']}', url: profile['avatarUrl'] as String?, size: 84),
                        const SizedBox(height: 12),
                        Text('${profile['name']}', style: const TextStyle(color: AppColors.heading, fontWeight: FontWeight.w800, fontSize: 24)),
                        Text('@${profile['username']} · ${profile['reputation']} ${tr('Reputation')}', style: const TextStyle(color: AppColors.muted)),
                      ],
                    ),
                  ),
                  const SizedBox(height: 12),
                  ProfileStats(profile: profile),
                  if ('${profile['bio'] ?? ''}'.isNotEmpty) Padding(padding: const EdgeInsets.only(top: 12), child: Text('${profile['bio']}')),
                  const SizedBox(height: 12),
                  Wrap(spacing: 8, runSpacing: 8, children: [for (final badge in (profile['badges'] as List<dynamic>? ?? const [])) Chip(label: Text('✦ $badge'))]),
                  if (!own) ...[
                    const SizedBox(height: 12),
                    OutlinedButton.icon(onPressed: _write, icon: const Icon(Icons.chat_bubble_outline), label: Text(tr('New message'))),
                  ],
                  const SizedBox(height: 20),
                  WorkbenchSection(userId: widget.userId),
                  const SizedBox(height: 20),
                  Text(tr('Ideas'), style: const TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700, fontSize: 18)),
                  const SizedBox(height: 8),
                  if (_posts.isEmpty) Text(tr('No ideas yet.'), style: const TextStyle(color: AppColors.muted)),
                  for (final post in _posts)
                    Card(
                      margin: const EdgeInsets.only(bottom: 8),
                      elevation: 0,
                      color: AppColors.surface,
                      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12), side: const BorderSide(color: AppColors.border)),
                      child: ListTile(
                        title: Text(post.title, maxLines: 1, overflow: TextOverflow.ellipsis, style: const TextStyle(fontWeight: FontWeight.w700)),
                        onTap: () => Navigator.of(context).push(MaterialPageRoute<void>(builder: (_) => PostDetailScreen(post: post))),
                      ),
                    ),
                ],
              ),
      ),
    );
  }
}
