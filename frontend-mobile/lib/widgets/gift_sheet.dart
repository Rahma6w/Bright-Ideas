// Bright Ideas — Widget Flutter réutilisable (gift_sheet) de l'interface mobile.
import 'package:flutter/material.dart';
import '../config/strings.dart';
import 'package:provider/provider.dart';

import '../config/app_theme.dart';
import '../models/credits.dart';
import '../models/post.dart';
import '../screens/credits_screen.dart';
import '../services/api_client.dart';
import '../services/bright_ideas_api.dart';
import '../state/session_controller.dart';
import 'gift_tiers.dart';

/// "Gift" on an idea: a sheet that slides up over the feed (no screen change).
/// The Sparks screen only opens when the member cannot afford the gift (the server answers 402).
/// Answers with what the idea received (or null if nothing was sent), so the card can show it at once.
Future<GiftResult?> showGiftSheet(BuildContext context, Post post) {
  return showModalBottomSheet<GiftResult>(
    context: context,
    isScrollControlled: true,
    backgroundColor: AppColors.bg,
    shape: const RoundedRectangleBorder(borderRadius: BorderRadius.vertical(top: Radius.circular(18))),
    builder: (_) => _GiftSheet(post: post),
  );
}

// Classe _GiftSheet : gère l'affichage ou la logique associée.
class _GiftSheet extends StatefulWidget {
  const _GiftSheet({required this.post});
  final Post post;

  @override
  State<_GiftSheet> createState() => _GiftSheetState();
}

// Classe _GiftSheetState : gère l'affichage ou la logique associée.
class _GiftSheetState extends State<_GiftSheet> {
  Catalog? _catalog;
  PostGifts? _state;
  String? _error;
  String? _selected;
  bool _sending = false;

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
      final catalog = await api.creditsCatalog();
      final state = await api.postGifts(widget.post.postId);
      if (!mounted) return;
      setState(() {
        _catalog = catalog;
        _state = state;
      });
    } on ApiException catch (exception) {
      if (mounted) setState(() => _error = exception.message);
    }
  }

  // Méthode _send : traite cette action ou construit l'interface.
  Future<void> _send(GiftInfo gift) async {
    if (_sending) return;
    final api = context.read<BrightIdeasApi>();
    final session = context.read<SessionController>();
    final navigator = Navigator.of(context);
    final messenger = ScaffoldMessenger.of(context);
    setState(() => _sending = true);
    try {
      final result = await api.sendGift(gift: gift.id, postId: widget.post.postId);
      session.updateCredits(result.balance);
      navigator.pop(result);
      messenger.showSnackBar(SnackBar(content: Text(result.message)));
    } on ApiException catch (exception) {
      if (exception.statusCode == 402) {
        // Not enough Sparks: the only time we leave the feed.
        navigator.pop();
        messenger.showSnackBar(const SnackBar(content: Text('You need more Sparks for this gift.')));
        await navigator.push(MaterialPageRoute<void>(builder: (_) => const CreditsScreen()));
        return;
      }
      messenger.showSnackBar(SnackBar(content: Text(exception.message)));
      if (mounted) setState(() => _sending = false);
    }
  }

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    final balance = context.watch<SessionController>().user?.credits ?? 0;
    final catalog = _catalog;
    final state = _state;
    final gift = catalog?.gifts.where((g) => g.id == _selected).firstOrNull;
    final freeBlocked = state != null && (state.freeGiftUsed || state.freeGiftsLeftToday <= 0);

    return Padding(
      padding: EdgeInsets.fromLTRB(20, 20, 20, 20 + MediaQuery.of(context).viewInsets.bottom),
      child: SingleChildScrollView(
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(tr('Send a gift'), style: TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700, fontSize: 20)),
            const SizedBox(height: 4),
            Text('“${widget.post.title}”', maxLines: 2, overflow: TextOverflow.ellipsis, style: const TextStyle(color: AppColors.muted)),
            const SizedBox(height: 12),
            if (_error != null)
              Text(_error!, style: const TextStyle(color: AppColors.danger))
            else if (catalog == null || state == null)
              const Center(child: Padding(padding: EdgeInsets.all(24), child: CircularProgressIndicator()))
            else ...[
              Text(
                'You have ${formatSparks(balance)} Sparks'
                '${state.boostTotal > 0 ? ' · this idea has +${formatSparks(state.boostTotal)} boost' : ''}',
                style: const TextStyle(color: AppColors.text),
              ),
              const SizedBox(height: 12),
              GiftTiers(
                gifts: catalog.gifts,
                selected: _selected,
                onSelect: (id) => setState(() => _selected = id),
                isDisabled: (g) => g.isFree && freeBlocked,
                hintFor: (g) {
                  if (!g.isFree) return null;
                  if (state.freeGiftUsed) return 'Already sent';
                  if (state.freeGiftsLeftToday <= 0) return 'Back tomorrow';
                  return null;
                },
              ),
              const SizedBox(height: 16),
              SizedBox(
                width: double.infinity,
                child: FilledButton(
                  onPressed: gift == null || _sending ? null : () => _send(gift),
                  child: Text(gift == null ? 'Choose a gift' : 'Send ${gift.name}'),
                ),
              ),
              const SizedBox(height: 8),
              const Center(
                child: Text('Support, not investment — gifts have no cash value.', style: TextStyle(color: AppColors.muted, fontSize: 11)),
              ),
            ],
          ],
        ),
      ),
    );
  }
}
