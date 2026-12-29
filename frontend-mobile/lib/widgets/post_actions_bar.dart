// Bright Ideas — Widget Flutter réutilisable (post_actions_bar) de l'interface mobile.
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:provider/provider.dart';

import '../config/app_theme.dart';
import '../models/post.dart';
import '../screens/idea_form_screen.dart';
import '../screens/login_screen.dart';
import '../services/api_client.dart';
import '../services/bright_ideas_api.dart';
import '../state/session_controller.dart';
import 'engagement_sheet.dart';
import 'gift_sheet.dart';
import 'gift_tiers.dart';

/// Every way of interacting with an idea, like the web app: Fire, Ice, replies and Save.
///  - Fire / Ice: one reaction per member. The same button again removes it; the other button replaces it.
///  - Save: adds or removes the idea from "Saved".
///  - Replies: shows the count; the detail screen has the reply box.
/// The server answers with the new numbers, and [onChanged] gives them to every list that shows the idea.
class PostActionsBar extends StatefulWidget {
  const PostActionsBar({super.key, required this.post, required this.onChanged, this.onRepliesTap});

  final Post post;
  final ValueChanged<Post> onChanged;
  final VoidCallback? onRepliesTap;

  @override
  State<PostActionsBar> createState() => _PostActionsBarState();
}

// Classe _PostActionsBarState : gère l'affichage ou la logique associée.
class _PostActionsBarState extends State<PostActionsBar> {
  bool _reacting = false;
  bool _saving = false;

  // Méthode _requireSignIn : traite cette action ou construit l'interface.
  Future<bool> _requireSignIn(String what) async {
    final session = context.read<SessionController>();
    final messenger = ScaffoldMessenger.of(context);
    final navigator = Navigator.of(context);
    if (await session.ensureSignedIn()) return true;
    messenger.showSnackBar(
      SnackBar(
        content: Text(session.autoSignInProblem ?? 'Sign in to $what.'),
        action: SnackBarAction(
          label: 'Sign in',
          onPressed: () => navigator.push(MaterialPageRoute<void>(builder: (_) => const LoginScreen())),
        ),
      ),
    );
    return false;
  }

  // Méthode _react : traite cette action ou construit l'interface.
  Future<void> _react(String type) async {
    if (_reacting) return;
    final post = widget.post;
    final onChanged = widget.onChanged;
    final api = context.read<BrightIdeasApi>();
    final messenger = ScaffoldMessenger.of(context);
    if (!await _requireSignIn('react to ideas')) return;
    SystemSound.play(SystemSoundType.click);
    if (post.viewerReaction == type) {
      HapticFeedback.selectionClick();
    } else {
      HapticFeedback.lightImpact();
    }
    if (mounted) setState(() => _reacting = true);
    try {
      final updated = post.viewerReaction == type
          ? await api.removeReaction(post.postId)
          : await api.react(post.postId, type);
      onChanged(post.copyWith(
        reactions: updated.reactions,
        viewerReaction: updated.viewerReaction,
        clearViewerReaction: updated.viewerReaction == null,
      ));
    } on ApiException catch (exception) {
      messenger.showSnackBar(SnackBar(content: Text(exception.message)));
    }
    if (mounted) setState(() => _reacting = false);
  }

  // Méthode _edit : traite cette action ou construit l'interface.
  Future<void> _edit() async {
    final post = widget.post;
    final onChanged = widget.onChanged;
    final api = context.read<BrightIdeasApi>();
    final changed = await Navigator.of(context).push<bool>(MaterialPageRoute<bool>(builder: (_) => IdeaFormScreen(post: post)));
    if (changed != true) return;
    try {
      onChanged(await api.post(post.postId));
    } on ApiException {
      // the idea was saved; the list shows the new version the next time it loads
    }
  }

  // Méthode _gift : traite cette action ou construit l'interface.
  Future<void> _gift() async {
    if (!await _requireSignIn('send gifts')) return;
    if (!mounted) return;
    final post = widget.post;
    final onChanged = widget.onChanged;
    final result = await showGiftSheet(context, post);
    // The idea shows its new gifts at once.
    if (result?.postGifts != null) onChanged(post.copyWith(gifts: result!.postGifts, boost: result.postBoost));
  }

  // Méthode _toggleSave : traite cette action ou construit l'interface.
  Future<void> _toggleSave() async {
    if (_saving) return;
    final post = widget.post;
    final onChanged = widget.onChanged;
    final api = context.read<BrightIdeasApi>();
    final messenger = ScaffoldMessenger.of(context);
    if (!await _requireSignIn('save ideas')) return;
    if (mounted) setState(() => _saving = true);
    try {
      if (post.saved) {
        await api.unsavePost(post.postId);
      } else {
        await api.savePost(post.postId);
      }
      onChanged(post.copyWith(saved: !post.saved));
      messenger.showSnackBar(
        SnackBar(
          content: Text(post.saved ? 'Removed from Saved' : 'Saved to Saved'),
          duration: const Duration(seconds: 2),
        ),
      );
    } on ApiException catch (exception) {
      messenger.showSnackBar(SnackBar(content: Text(exception.message)));
    }
    if (mounted) setState(() => _saving = false);
  }

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    final post = widget.post;
    final reactionsOn = post.communityReactionEnabled;
    return Wrap(
      spacing: 8,
      runSpacing: 8,
      crossAxisAlignment: WrapCrossAlignment.center,
      children: [
        _ActionChip(
          label: 'Fire',
          icon: post.viewerReaction == 'FIRE' ? Icons.local_fire_department : Icons.local_fire_department_outlined,
          count: post.reactions.fire,
          color: AppColors.fire,
          softColor: AppColors.fireSoft,
          active: post.viewerReaction == 'FIRE',
          enabled: reactionsOn,
          onTap: () => _react('FIRE'),
        ),
        _ActionChip(
          label: 'Ice',
          icon: Icons.ac_unit,
          count: post.reactions.ice,
          color: AppColors.ice,
          softColor: AppColors.iceSoft,
          active: post.viewerReaction == 'ICE',
          enabled: reactionsOn,
          onTap: () => _react('ICE'),
        ),
        _ActionChip(
          label: 'Replies',
          icon: Icons.chat_bubble_outline,
          count: post.replyCount,
          color: AppColors.muted,
          softColor: AppColors.surface,
          active: false,
          enabled: widget.onRepliesTap != null,
          showLabel: false,
          onTap: widget.onRepliesTap ?? () {},
        ),
        _ActionChip(
          label: 'Who reacted',
          icon: Icons.people_outline,
          color: AppColors.muted,
          softColor: AppColors.surface,
          active: false,
          enabled: true,
          showLabel: false,
          onTap: () => showEngagementSheet(context, post.postId),
        ),
        // The gifts the idea received, like the Fire / Ice counters.
        for (final id in giftOrder)
          if ((post.gifts[id] ?? 0) > 0) _GiftChip(giftId: id, count: post.gifts[id]!),
        // You can't gift your own idea.
        if (post.author.userId != context.watch<SessionController>().user?.userId)
          _ActionChip(
            label: 'Gift',
            icon: Icons.card_giftcard,
            color: AppColors.fire,
            softColor: AppColors.fireSoft,
            active: false,
            enabled: true,
            onTap: _gift,
          ),
        // Only the author can edit an idea (title, visibility, files...).
        if (post.author.userId == context.watch<SessionController>().user?.userId)
          _ActionChip(
            label: 'Edit',
            icon: Icons.edit_outlined,
            color: AppColors.muted,
            softColor: AppColors.surface,
            active: false,
            enabled: true,
            onTap: _edit,
          ),
        _ActionChip(
          label: post.saved ? 'Saved' : 'Save',
          icon: post.saved ? Icons.bookmark : Icons.bookmark_border,
          color: AppColors.saved,
          softColor: AppColors.warmSoft,
          active: post.saved,
          enabled: true,
          onTap: _toggleSave,
        ),
      ],
    );
  }
}

// Classe _ActionChip : gère l'affichage ou la logique associée.
class _ActionChip extends StatelessWidget {
  const _ActionChip({
    required this.label,
    required this.icon,
    required this.color,
    required this.softColor,
    required this.active,
    required this.enabled,
    required this.onTap,
    this.count,
    this.showLabel = true,
  });

  final String label;
  final IconData icon;
  final int? count;
  final Color color;
  final Color softColor;
  final bool active;
  final bool enabled;
  final bool showLabel;
  final VoidCallback onTap;

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    final foreground = active ? color : AppColors.muted;
    return Opacity(
      opacity: enabled ? 1 : 0.45,
      child: Semantics(
        button: true,
        selected: active,
        label: count == null ? label : '$label, $count',
        excludeSemantics: true,
        child: Material(
          color: active ? softColor : AppColors.surface,
          shape: StadiumBorder(side: BorderSide(color: active ? color : AppColors.border)),
          child: InkWell(
            customBorder: const StadiumBorder(),
            onTap: enabled ? onTap : null,
            child: Padding(
              padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
              child: Row(
                mainAxisSize: MainAxisSize.min,
                children: [
                  Icon(icon, size: 18, color: foreground),
                  if (showLabel) ...[
                    const SizedBox(width: 6),
                    Text(label, style: TextStyle(color: foreground, fontWeight: FontWeight.w700, fontSize: 13)),
                  ],
                  if (count != null) ...[
                    const SizedBox(width: 6),
                    Text('$count', style: TextStyle(color: foreground, fontWeight: FontWeight.w700, fontSize: 13)),
                  ],
                ],
              ),
            ),
          ),
        ),
      ),
    );
  }
}

/// One kind of gift the idea received: its picture and how many.
class _GiftChip extends StatelessWidget {
  const _GiftChip({required this.giftId, required this.count});
  final String giftId;
  final int count;

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    return Semantics(
      label: '$count ${giftLabels[giftId] ?? giftId}',
      excludeSemantics: true,
      child: Container(
        padding: const EdgeInsets.fromLTRB(8, 4, 12, 4),
        decoration: BoxDecoration(
          color: AppColors.surface,
          borderRadius: BorderRadius.circular(999),
          border: Border.all(color: AppColors.border),
        ),
        child: Row(
          mainAxisSize: MainAxisSize.min,
          children: [
            GiftImage(giftId, size: 24),
            const SizedBox(width: 6),
            Text('$count', style: const TextStyle(color: AppColors.text, fontWeight: FontWeight.w700, fontSize: 13)),
          ],
        ),
      ),
    );
  }
}
