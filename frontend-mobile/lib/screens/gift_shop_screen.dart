// Bright Ideas — Écran Flutter (gift_shop_screen) de l'application mobile Android.
import 'package:flutter/material.dart';
import '../config/strings.dart';
import 'package:provider/provider.dart';

import '../config/app_theme.dart';
import '../models/credits.dart';
import '../services/api_client.dart';
import '../services/bright_ideas_api.dart';
import '../state/session_controller.dart';
import '../widgets/gift_tiers.dart';
import '../widgets/state_messages.dart';
import 'credits_screen.dart';

/// Gift shop: pick a gift and send it straight to a member (to gift an idea, press "Gift" under it in the feed).
class GiftShopScreen extends StatefulWidget {
  const GiftShopScreen({super.key});

  @override
  State<GiftShopScreen> createState() => _GiftShopScreenState();
}

// Classe _GiftShopScreenState : gère l'affichage ou la logique associée.
class _GiftShopScreenState extends State<GiftShopScreen> {
  Catalog? _catalog;
  String? _error;
  String? _selected;

  @override
  // Méthode initState : traite cette action ou construit l'interface.
  void initState() {
    super.initState();
    _load();
  }

  // Méthode _load : traite cette action ou construit l'interface.
  Future<void> _load() async {
    final api = context.read<BrightIdeasApi>();
    setState(() => _error = null);
    try {
      final catalog = await api.creditsCatalog();
      if (mounted) setState(() => _catalog = catalog);
    } on ApiException catch (exception) {
      if (mounted) setState(() => _error = exception.message);
    }
  }

  // Méthode _chooseRecipient : traite cette action ou construit l'interface.
  Future<void> _chooseRecipient(GiftInfo gift) async {
    final username = TextEditingController();
    final note = TextEditingController();
    final sent = await showDialog<bool>(
      context: context,
      builder: (dialogContext) => AlertDialog(
        title: Text('Send ${gift.name}'),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            TextField(controller: username, autofocus: true, decoration: const InputDecoration(labelText: 'Username', hintText: '@mayachen')),
            const SizedBox(height: 8),
            TextField(controller: note, maxLength: 140, decoration: const InputDecoration(labelText: 'Note (optional)')),
          ],
        ),
        actions: [
          TextButton(onPressed: () => Navigator.of(dialogContext).pop(false), child: Text(tr('Cancel'))),
          FilledButton(onPressed: () => Navigator.of(dialogContext).pop(true), child: Text(tr('Send selected gift'))),
        ],
      ),
    );
    final recipient = username.text.trim();
    final message = note.text;
    username.dispose();
    note.dispose();
    if (sent != true || recipient.isEmpty || !mounted) return;
    await _send(gift, recipient, message);
  }

  // Méthode _send : traite cette action ou construit l'interface.
  Future<void> _send(GiftInfo gift, String recipient, String note) async {
    final api = context.read<BrightIdeasApi>();
    final session = context.read<SessionController>();
    final navigator = Navigator.of(context);
    final messenger = ScaffoldMessenger.of(context);
    try {
      final result = await api.sendGift(gift: gift.id, recipientUsername: recipient, note: note);
      session.updateCredits(result.balance);
      messenger.showSnackBar(SnackBar(content: Text(result.message)));
    } on ApiException catch (exception) {
      if (exception.statusCode == 402) {
        messenger.showSnackBar(const SnackBar(content: Text('You need more Sparks for this gift.')));
        await navigator.push(MaterialPageRoute<void>(builder: (_) => const CreditsScreen()));
      } else {
        messenger.showSnackBar(SnackBar(content: Text(exception.message)));
      }
    }
  }

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    final balance = context.watch<SessionController>().user?.credits ?? 0;
    final catalog = _catalog;
    final gift = catalog?.gifts.where((g) => g.id == _selected).firstOrNull;
    return Scaffold(
      appBar: AppBar(title: Text(tr('Gift shop'))),
      body: _error != null
          ? ErrorMessage(message: _error!, onRetry: _load)
          : catalog == null
              ? const Center(child: CircularProgressIndicator())
              : ListView(
                  padding: const EdgeInsets.all(20),
                  children: [
                    Container(
                      padding: const EdgeInsets.all(20),
                      decoration: BoxDecoration(color: AppColors.warmSoft, borderRadius: BorderRadius.circular(16)),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text(tr('You have'), style: TextStyle(color: AppColors.muted)),
                          Text('${formatSparks(balance)} Sparks',
                              style: const TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700, fontSize: 28)),
                          const SizedBox(height: 8),
                          OutlinedButton(
                            onPressed: () => Navigator.of(context).push(MaterialPageRoute<void>(builder: (_) => const CreditsScreen())),
                            child: Text(tr('Get more Sparks')),
                          ),
                        ],
                      ),
                    ),
                    const SizedBox(height: 20),
                    GiftTiers(gifts: catalog.gifts, selected: _selected, onSelect: (id) => setState(() => _selected = id)),
                    const SizedBox(height: 20),
                    FilledButton(
                      onPressed: gift == null ? null : () => _chooseRecipient(gift),
                      child: Text(gift == null ? 'Choose a gift' : 'Choose recipient for ${gift.name}'),
                    ),
                    const SizedBox(height: 10),
                    const Text(
                      'Support, not investment — gifts have no cash value. To gift an idea, press “Gift” under it in the feed.',
                      style: TextStyle(color: AppColors.muted, fontSize: 12),
                    ),
                  ],
                ),
    );
  }
}
