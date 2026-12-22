import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../core/routes.dart';
import '../core/theme.dart';
import '../data/admin_repository.dart';
import '../data/api_client.dart';
import '../data/models/admin_publication.dart';
import '../widgets/app_buttons.dart';
import '../widgets/danger_button.dart';
import '../widgets/message_banner.dart';
import '../widgets/status_chip.dart';
import 'login_screen.dart';

/// Détail d'une publication et modération : masquer / rétablir, chacune avec une confirmation.
/// La modération ne modifie ni le contenu ni le propriétaire de la publication.
class AdminPublicationDetailScreen extends StatefulWidget {
  const AdminPublicationDetailScreen({super.key, required this.publicationId});

  final String publicationId;

  @override
  State<AdminPublicationDetailScreen> createState() => _AdminPublicationDetailScreenState();
}

class _AdminPublicationDetailScreenState extends State<AdminPublicationDetailScreen> {
  AdminPublication? _item;
  bool _busy = false;
  String? _error;
  String? _success;

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    final repository = context.read<AdminRepository>();
    setState(() => _error = null);
    try {
      final item = await repository.getPublication(widget.publicationId);
      if (!mounted) return;
      setState(() => _item = item);
    } on ApiException catch (error) {
      _fail(error);
    }
  }

  Future<void> _change(Future<AdminPublication> Function(AdminRepository) action, String message) async {
    final repository = context.read<AdminRepository>();
    setState(() {
      _busy = true;
      _error = null;
      _success = null;
    });
    try {
      final item = await action(repository);
      if (!mounted) return;
      setState(() {
        _item = item;
        _success = message;
        _busy = false;
      });
    } on ApiException catch (error) {
      _fail(error);
    }
  }

  void _fail(ApiException error) {
    if (!mounted) return;
    if (error.statusCode == 401) {
      Navigator.of(context).pushNamedAndRemoveUntil(
        AppRoutes.login,
        (route) => false,
        arguments: const LoginArguments(notice: 'Your session has ended. Please sign in again.'),
      );
      return;
    }
    setState(() {
      _error = error.message;
      _busy = false;
    });
  }

  Future<bool> _confirm({
    required String title,
    required String text,
    required String confirmLabel,
    bool danger = false,
  }) async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (dialogContext) => AlertDialog(
        title: Text(title),
        content: Text(text),
        actions: [
          TextButton(
            autofocus: true,
            onPressed: () => Navigator.of(dialogContext).pop(false),
            child: const Text('Cancel'),
          ),
          TextButton(
            style: danger ? TextButton.styleFrom(foregroundColor: AppColors.error) : null,
            onPressed: () => Navigator.of(dialogContext).pop(true),
            child: Text(confirmLabel),
          ),
        ],
      ),
    );
    return confirmed == true && mounted;
  }

  Future<void> _hide(AdminPublication item) async {
    final ok = await _confirm(
      title: 'Hide “${item.title}”?',
      text: 'It will no longer be shown to members. The author keeps ownership and you can restore it at any time.',
      confirmLabel: 'Hide publication',
      danger: true,
    );
    if (ok) await _change((repository) => repository.hidePublication(item.id), 'Publication hidden.');
  }

  Future<void> _restore(AdminPublication item) async {
    final ok = await _confirm(
      title: 'Restore “${item.title}”?',
      text: 'It will be shown to members again.',
      confirmLabel: 'Restore publication',
    );
    if (ok) await _change((repository) => repository.restorePublication(item.id), 'Publication restored.');
  }

  @override
  Widget build(BuildContext context) {
    final item = _item;
    return Scaffold(
      appBar: AppBar(
        title: const Text('Publication details', style: TextStyle(fontWeight: FontWeight.w700)),
        backgroundColor: AppColors.page,
        foregroundColor: AppColors.navy,
        elevation: 0,
        scrolledUnderElevation: 0,
      ),
      body: SafeArea(
        child: SingleChildScrollView(
          padding: const EdgeInsets.all(16),
          child: Center(
            child: ConstrainedBox(
              constraints: const BoxConstraints(maxWidth: 480),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  if (_error != null) ...[
                    MessageBanner.error(_error!),
                    const SizedBox(height: 12),
                  ],
                  if (_success != null) ...[
                    MessageBanner.success(_success!),
                    const SizedBox(height: 12),
                  ],
                  if (item == null && _error == null)
                    const Padding(padding: EdgeInsets.all(32), child: Center(child: CircularProgressIndicator())),
                  if (item == null && _error != null) SecondaryButton(label: 'Try again', onPressed: _load),
                  if (item != null) _buildDetails(item),
                ],
              ),
            ),
          ),
        ),
      ),
    );
  }

  Widget _buildDetails(AdminPublication item) {
    return Container(
      padding: const EdgeInsets.all(20),
      decoration: BoxDecoration(
        color: AppColors.surface,
        borderRadius: BorderRadius.circular(16),
        border: Border.all(color: AppColors.border),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          _Fact('Title', Text(item.title)),
          _Fact('Author', Text(item.authorName ?? 'Unknown author (the account no longer exists)')),
          _Fact('Category', Text(item.category ?? '-')),
          _Fact('Visibility', Text(item.visibility ?? '-')),
          _Fact('Created', Text(_date(item.createdAt))),
          _Fact('Last updated', Text(_date(item.updatedAt))),
          _Fact(
            'Moderation',
            Align(
              alignment: Alignment.centerLeft,
              child: StatusChip(suspended: item.hidden, activeLabel: 'Visible', suspendedLabel: 'Hidden'),
            ),
          ),
          if (item.hidden) _Fact('Hidden on', Text(_date(item.hiddenAt))),
          _Fact('Description', Text(item.description ?? 'No description.')),
          const SizedBox(height: 4),
          if (item.hidden)
            PrimaryButton(label: 'Restore publication', loading: _busy, onPressed: () => _restore(item))
          else
            DangerButton(label: 'Hide publication', loading: _busy, onPressed: () => _hide(item)),
        ],
      ),
    );
  }

  static String _date(DateTime? value) {
    if (value == null) return '-';
    final local = value.toLocal();
    String two(int n) => n.toString().padLeft(2, '0');
    return '${two(local.day)}/${two(local.month)}/${local.year}';
  }
}

class _Fact extends StatelessWidget {
  const _Fact(this.label, this.value);

  final String label;
  final Widget value;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 14),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(label, style: const TextStyle(fontSize: 12, fontWeight: FontWeight.w700, color: AppColors.muted)),
          const SizedBox(height: 4),
          DefaultTextStyle.merge(style: const TextStyle(fontSize: 15), child: value),
        ],
      ),
    );
  }
}
