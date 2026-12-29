// Bright Ideas — Écran Flutter (credits_screen) de l'application mobile Android.
import 'package:flutter/material.dart';
import '../config/strings.dart';
import 'package:provider/provider.dart';
import '../widgets/card_payment_dialog.dart';
import '../config/app_theme.dart';
import '../models/credits.dart';
import '../services/api_client.dart';
import '../services/bright_ideas_api.dart';
import '../state/session_controller.dart';
import '../utils/format.dart';
import '../widgets/gift_tiers.dart';
import '../widgets/state_messages.dart';

/// Sparks: balance, packs (a pretend purchase) and "Where your support goes".
class CreditsScreen extends StatefulWidget {
  const CreditsScreen({super.key});

  @override
  State<CreditsScreen> createState() => _CreditsScreenState();
}

// Classe _CreditsScreenState : gère l'affichage ou la logique associée.
class _CreditsScreenState extends State<CreditsScreen> {
  Catalog? _catalog;
  CreditSummary? _summary;
  String? _error;
  String? _buying;

  @override
  // Méthode initState : traite cette action ou construit l'interface.
  void initState() {
    super.initState();
    _load();
  }

  // Méthode _load : traite cette action ou construit l'interface.
  Future<void> _load() async {
    final api = context.read<BrightIdeasApi>();
    final session = context.read<SessionController>();
    setState(() => _error = null);
    try {
      final catalog = await api.creditsCatalog();
      final summary = await api.creditsSummary();
      session.updateCredits(summary.balance);
      if (!mounted) return;
      setState(() {
        _catalog = catalog;
        _summary = summary;
      });
    } on ApiException catch (exception) {
      if (mounted) setState(() => _error = exception.message);
    }
  }

  // Méthode _buy : traite cette action ou construit l'interface.
  Future<void> _buy(PackInfo pack) async {
    if (_buying != null) return;
    if (!await showCardPaymentDialog(context, pack)) return;
    if (!mounted) return;
    final api = context.read<BrightIdeasApi>();
    final session = context.read<SessionController>();
    final messenger = ScaffoldMessenger.of(context);
    setState(() => _buying = pack.id);
    try {
      final summary = await api.buySparks(pack.id);
      session.updateCredits(summary.balance);
      if (mounted) setState(() => _summary = summary);
      messenger.showSnackBar(SnackBar(content: Text('${formatSparks(pack.sparks)} demo Sparks added')));
    } on ApiException catch (exception) {
      messenger.showSnackBar(SnackBar(content: Text(exception.message)));
    }
    if (mounted) setState(() => _buying = null);
  }

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    final catalog = _catalog;
    final summary = _summary;
    return Scaffold(
      appBar: AppBar(title: Text(tr('Sparks'))),
      body: _error != null
          ? ErrorMessage(message: _error!, onRetry: _load)
          : catalog == null || summary == null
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
                          Text(tr('Your balance'), style: TextStyle(color: AppColors.muted)),
                          Text('${formatSparks(summary.balance)} Sparks',
                              style: const TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700, fontSize: 32)),
                        ],
                      ),
                    ),
                    const SizedBox(height: 24),
                    Text(tr('Get Sparks'), style: TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700, fontSize: 18)),
                    const SizedBox(height: 10),
                    for (final pack in catalog.packs) ...[
                      _PackCard(pack: pack, busy: _buying == pack.id, disabled: _buying != null, onBuy: () => _buy(pack)),
                      const SizedBox(height: 10),
                    ],
                    Text(tr('Demo only · No payment collected'), style: TextStyle(color: AppColors.muted, fontSize: 12)),
                    const SizedBox(height: 24),
                    Text(tr('Recent purchases'), style: TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700, fontSize: 18)),
                    const SizedBox(height: 10),
                    if (summary.history.where((e) => e.kind == 'PURCHASE').isEmpty)
                      Text(tr('No top-ups yet.'), style: TextStyle(color: AppColors.muted))
                    else
                      for (final entry in summary.history.where((e) => e.kind == 'PURCHASE')) _HistoryRow(entry: entry),
                    const SizedBox(height: 24),
                    Text(tr('Gifts sent & received'), style: TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700, fontSize: 18)),
                    const SizedBox(height: 10),
                    if (summary.history.where((e) => e.kind != 'PURCHASE').isEmpty)
                      Text(tr('No gifts yet. Press “Gift” under an idea to send your first one.'), style: TextStyle(color: AppColors.muted))
                    else
                      for (final entry in summary.history.where((e) => e.kind != 'PURCHASE')) _HistoryRow(entry: entry),
                    const SizedBox(height: 16),
                    Text(tr('Sparks are simulated, non-transferable and have no cash value.'),
                        style: TextStyle(color: AppColors.muted, fontSize: 12)),
                  ],
                ),
    );
  }
}

// Classe _PackCard : gère l'affichage ou la logique associée.
class _PackCard extends StatelessWidget {
  const _PackCard({required this.pack, required this.busy, required this.disabled, required this.onBuy});
  final PackInfo pack;
  final bool busy;
  final bool disabled;
  final VoidCallback onBuy;

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: AppColors.surface,
        borderRadius: BorderRadius.circular(14),
        border: Border.all(color: AppColors.border),
      ),
      child: Row(
        children: [
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(pack.tagline, style: const TextStyle(color: AppColors.muted, fontSize: 12)),
                Text('${formatSparks(pack.sparks)} Sparks',
                    style: const TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700, fontSize: 18)),
                Text(formatDinars(pack.priceMillimes), style: const TextStyle(color: AppColors.fire, fontWeight: FontWeight.w700)),
              ],
            ),
          ),
                    OutlinedButton(
                      style: OutlinedButton.styleFrom(minimumSize: const Size(0, 44)),
                      onPressed: disabled ? null : onBuy,
                      child: Text(busy ? 'Adding…' : 'Simulate purchase'),),
        ],
      ),
    );
  }
}

// Classe _HistoryRow : gère l'affichage ou la logique associée.
class _HistoryRow extends StatelessWidget {
  const _HistoryRow({required this.entry});
  final CreditEntry entry;

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    final sign = entry.amount > 0 ? '+' : (entry.amount < 0 ? '−' : '');
    final amount = entry.amount == 0 ? '' : '$sign${formatSparks(entry.amount.abs())}';
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 8),
      child: Row(
        children: [
          if (entry.gift != null) ...[GiftImage(entry.gift!, size: 28), const SizedBox(width: 10)],
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(entry.description, style: const TextStyle(color: AppColors.text)),
                Text(formatRelativeTime(entry.createdAt), style: const TextStyle(color: AppColors.muted, fontSize: 11)),
              ],
            ),
          ),
          Text(amount,
              style: TextStyle(color: entry.amount < 0 ? AppColors.fire : AppColors.primary, fontWeight: FontWeight.w700)),
        ],
      ),
    );
  }
}
