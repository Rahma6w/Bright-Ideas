// Bright Ideas — Écran Flutter (post_detail_screen) de l'application mobile Android.
import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../config/app_theme.dart';
import '../config/strings.dart';
import '../models/comment.dart';
import '../models/post.dart';
import '../services/api_client.dart';
import '../services/bright_ideas_api.dart';
import '../state/post_sync.dart';
import '../state/session_controller.dart';
import '../utils/format.dart';
import '../widgets/avatar.dart';
import '../widgets/category_badge.dart';
import '../widgets/net_image.dart';
import '../widgets/post_actions_bar.dart';
import '../widgets/report_sheet.dart';
import '../widgets/state_messages.dart';
import 'login_screen.dart';

/// One idea in full, with its replies and every interaction: Fire, Ice, Save and a reply box.
/// The card that was tapped is shown at once, then refreshed from the API.
class PostDetailScreen extends StatefulWidget {
  const PostDetailScreen({super.key, required this.post});
  final Post post;

  @override
  State<PostDetailScreen> createState() => _PostDetailScreenState();
}

// Classe _PostDetailScreenState : gère l'affichage ou la logique associée.
class _PostDetailScreenState extends State<PostDetailScreen> {
  late Post _post = widget.post;
  late final PostSync _sync;
  final ScrollController _scroll = ScrollController();
  final TextEditingController _reply = TextEditingController();
  List<Comment> _comments = const [];
  bool _loading = true;
  bool _sendingReply = false;
  String? _error;

  @override
  // Méthode initState : traite cette action ou construit l'interface.
  void initState() {
    super.initState();
    _sync = context.read<PostSync>();
    _load();
  }

  @override
  // Méthode dispose : traite cette action ou construit l'interface.
  void dispose() {
    _scroll.dispose();
    _reply.dispose();
    super.dispose();
  }

  // Méthode _load : traite cette action ou construit l'interface.
  Future<void> _load() async {
    final api = context.read<BrightIdeasApi>();
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final fresh = await api.post(widget.post.postId);
      final replies = await api.comments(widget.post.postId);
      if (!mounted) return;
      setState(() {
        _post = fresh;
        _comments = replies;
        _loading = false;
      });
    } on ApiException catch (exception) {
      if (!mounted) return;
      setState(() {
        _error = exception.message;
        _loading = false;
      });
    }
  }

  /// Fire, Ice or Save changed: show it here and in the feed and Saved lists.
  void _postChanged(Post updated) {
    if (mounted) setState(() => _post = updated);
    _sync.apply(updated);
  }

  // Méthode _sendReply : traite cette action ou construit l'interface.
  Future<void> _sendReply() async {
    final text = _reply.text.trim();
    if (text.isEmpty || _sendingReply) return;
    final api = context.read<BrightIdeasApi>();
    final session = context.read<SessionController>();
    final messenger = ScaffoldMessenger.of(context);
    final navigator = Navigator.of(context);

    if (!await session.ensureSignedIn()) {
      messenger.showSnackBar(
        SnackBar(
          content: Text(session.autoSignInProblem ?? 'Sign in to join the conversation.'),
          action: SnackBarAction(
            label: 'Sign in',
            onPressed: () => navigator.push(MaterialPageRoute<void>(builder: (_) => const LoginScreen())),
          ),
        ),
      );
      return;
    }
    if (mounted) setState(() => _sendingReply = true);
    try {
      final comment = await api.createComment(_post.postId, text);
      if (!mounted) return;
      final repliesLoaded = !_loading && _error == null;
      final replies = [..._comments, comment];
      final updated = _post.copyWith(replyCount: repliesLoaded ? replies.length : _post.replyCount + 1);
      setState(() {
        _comments = replies;
        _post = updated;
        _reply.clear();
        _sendingReply = false;
      });
      _sync.apply(updated);
      messenger.showSnackBar(const SnackBar(content: Text('Your reply was added'), duration: Duration(seconds: 2)));
      WidgetsBinding.instance.addPostFrameCallback((_) {
        if (_scroll.hasClients) {
          _scroll.animateTo(_scroll.position.maxScrollExtent, duration: const Duration(milliseconds: 250), curve: Curves.easeOut);
        }
      });
    } on ApiException catch (exception) {
      messenger.showSnackBar(SnackBar(content: Text(exception.message)));
      if (mounted) setState(() => _sendingReply = false);
    }
  }

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    final post = _post;
    final cover = post.coverImage;
    final replyTotal = _loading || _error != null ? post.replyCount : _comments.length;
    return Scaffold(
      appBar: AppTheme.appBar(
        title: 'Idea',
        actions: [
          if (context.watch<SessionController>().user?.userId != _post.author.userId)
            IconButton(
              tooltip: tr('Report idea'),
              icon: const Icon(Icons.flag_outlined),
              onPressed: () async {
                if (await context.read<SessionController>().ensureSignedIn() && context.mounted) {
                  showReportSheet(context, isProfile: false, targetId: _post.postId);
                }
              },
            ),
        ],
      ),
      body: Column(
        children: [
          Expanded(
            child: ListView(
              controller: _scroll,
              padding: const EdgeInsets.fromLTRB(16, 8, 16, 24),
              children: [
                Row(
                  children: [
                    Avatar(name: post.author.name, url: post.author.avatarUrl, size: 40),
                    const SizedBox(width: 10),
                    Expanded(
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text(post.author.name, style: const TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700)),
                          Text(formatRelativeTime(post.publishedAt), style: const TextStyle(color: AppColors.muted, fontSize: 13)),
                        ],
                      ),
                    ),
                    CategoryBadge(post.category),
                  ],
                ),
                const SizedBox(height: 16),
                Text(post.title, style: const TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700, fontSize: 26, height: 1.2)),
                if (cover != null) ...[
                  const SizedBox(height: 16),
                  ClipRRect(
                    borderRadius: BorderRadius.circular(14),
                    child: AspectRatio(aspectRatio: 16 / 10, child: NetImage(cover)),
                  ),
                ],
                const SizedBox(height: 16),
                Text(post.description, style: const TextStyle(color: AppColors.text, fontSize: 16, height: 1.5)),
                const SizedBox(height: 18),
                PostActionsBar(post: post, onChanged: _postChanged),
                const Divider(height: 40, color: AppColors.border),
                Text(
                  pluralise(replyTotal, 'reply', 'replies'),
                  style: const TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700, fontSize: 18),
                ),
                const SizedBox(height: 12),
                if (_loading)
                  const Loading()
                else if (_error != null)
                  ErrorMessage(message: _error!, onRetry: _load)
                else if (_comments.isEmpty)
                  const EmptyMessage(title: 'No replies yet', text: 'Be the first to reply.')
                else
                  for (final comment in _comments) _CommentTile(comment: comment),
              ],
            ),
          ),
          _ReplyBox(controller: _reply, sending: _sendingReply, onSend: _sendReply),
        ],
      ),
    );
  }
}

// Classe _ReplyBox : gère l'affichage ou la logique associée.
class _ReplyBox extends StatelessWidget {
  const _ReplyBox({required this.controller, required this.sending, required this.onSend});

  final TextEditingController controller;
  final bool sending;
  final VoidCallback onSend;

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    return Container(
      decoration: const BoxDecoration(color: AppColors.surface, border: Border(top: BorderSide(color: AppColors.border))),
      child: SafeArea(
        top: false,
        child: Padding(
          padding: const EdgeInsets.fromLTRB(12, 8, 8, 8),
          child: Row(
            crossAxisAlignment: CrossAxisAlignment.end,
            children: [
              Expanded(
                child: TextField(
                  controller: controller,
                  minLines: 1,
                  maxLines: 4,
                  maxLength: 1000,
                  textCapitalization: TextCapitalization.sentences,
                  decoration: AppTheme.inputDecoration(hint: 'Write a reply…').copyWith(counterText: ''),
                ),
              ),
              const SizedBox(width: 8),
              IconButton.filled(
                tooltip: 'Send reply',
                onPressed: sending ? null : onSend,
                icon: sending
                    ? const SizedBox(width: 18, height: 18, child: CircularProgressIndicator(strokeWidth: 2, color: Colors.white))
                    : const Icon(Icons.send),
                style: IconButton.styleFrom(backgroundColor: AppColors.primary, foregroundColor: Colors.white),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

// Classe _CommentTile : gère l'affichage ou la logique associée.
class _CommentTile extends StatelessWidget {
  const _CommentTile({required this.comment});
  final Comment comment;

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    return Container(
      margin: const EdgeInsets.only(bottom: 10),
      padding: const EdgeInsets.all(14),
      decoration: BoxDecoration(
        color: AppColors.surface,
        borderRadius: BorderRadius.circular(14),
        border: Border.all(color: AppColors.border),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            children: [
              Avatar(name: comment.author.name, url: comment.author.avatarUrl, size: 28),
              const SizedBox(width: 8),
              Expanded(
                child: Text(
                  '${comment.author.name} · ${formatRelativeTime(comment.createdAt)}',
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                  style: const TextStyle(color: AppColors.muted, fontSize: 13),
                ),
              ),
            ],
          ),
          const SizedBox(height: 8),
          Text(comment.body, style: const TextStyle(color: AppColors.text, fontSize: 15, height: 1.45)),
        ],
      ),
    );
  }
}
