import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../core/routes.dart';
import '../core/theme.dart';
import '../data/admin_repository.dart';
import '../data/api_client.dart';
import '../data/models/admin_user.dart';
import '../widgets/app_buttons.dart';
import '../widgets/danger_button.dart';
import '../widgets/message_banner.dart';
import '../widgets/status_chip.dart';
import 'login_screen.dart';

/// Détail d'un compte et actions de suspension / réactivation.
/// Seuls les comptes membres se suspendent : le serveur refuse aussi les comptes administrateur.
class AdminUserDetailScreen extends StatefulWidget {
  const AdminUserDetailScreen({super.key, required this.userId});

  final String userId;

  @override
  State<AdminUserDetailScreen> createState() => _AdminUserDetailScreenState();
}

class _AdminUserDetailScreenState extends State<AdminUserDetailScreen> {
  AdminUser? _user;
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
      final user = await repository.getUser(widget.userId);
      if (!mounted) return;
      setState(() => _user = user);
    } on ApiException catch (error) {
      _fail(error);
    }
  }

  Future<void> _change(Future<AdminUser> Function(AdminRepository) action, String message) async {
    final repository = context.read<AdminRepository>();
    setState(() {
      _busy = true;
      _error = null;
      _success = null;
    });
    try {
      final user = await action(repository);
      if (!mounted) return;
      setState(() {
        _user = user;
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

  Future<void> _confirmSuspend(AdminUser user) async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (dialogContext) => AlertDialog(
        title: Text('Suspend ${user.fullName}?'),
        content: const Text(
          'They will be signed out right away and won’t be able to sign in until you reactivate the account.',
        ),
        actions: [
          TextButton(
            autofocus: true,
            onPressed: () => Navigator.of(dialogContext).pop(false),
            child: const Text('Cancel'),
          ),
          TextButton(
            style: TextButton.styleFrom(foregroundColor: AppColors.error),
            onPressed: () => Navigator.of(dialogContext).pop(true),
            child: const Text('Suspend account'),
          ),
        ],
      ),
    );
    if (confirmed == true && mounted) {
      await _change((repository) => repository.suspend(user.id), 'Account suspended.');
    }
  }

  Future<void> _confirmReactivate(AdminUser user) async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (dialogContext) => AlertDialog(
        title: Text('Reactivate ${user.fullName}?'),
        content: const Text('They will be able to sign in again.'),
        actions: [
          TextButton(
            autofocus: true,
            onPressed: () => Navigator.of(dialogContext).pop(false),
            child: const Text('Cancel'),
          ),
          TextButton(
            onPressed: () => Navigator.of(dialogContext).pop(true),
            child: const Text('Reactivate account'),
          ),
        ],
      ),
    );
    if (confirmed == true && mounted) {
      await _change((repository) => repository.reactivate(user.id), 'Account reactivated.');
    }
  }

  @override
  Widget build(BuildContext context) {
    final user = _user;
    return Scaffold(
      appBar: AppBar(
        title: const Text('User details', style: TextStyle(fontWeight: FontWeight.w700)),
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
                  if (user == null && _error == null)
                    const Padding(
                      padding: EdgeInsets.all(32),
                      child: Center(child: CircularProgressIndicator()),
                    ),
                  if (user == null && _error != null) SecondaryButton(label: 'Try again', onPressed: _load),
                  if (user != null) _buildDetails(user),
                ],
              ),
            ),
          ),
        ),
      ),
    );
  }

  Widget _buildDetails(AdminUser user) {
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
          _Fact('Name', Text(user.fullName)),
          _Fact('Email', Text(user.email)),
          _Fact('Role', Text(user.isAdmin ? 'Administrator' : 'Member')),
          _Fact('Status', Align(alignment: Alignment.centerLeft, child: StatusChip(suspended: user.isSuspended))),
          _Fact('Joined', Text(_date(user.createdAt))),
          _Fact('Last updated', Text(_date(user.updatedAt))),
          if (user.suspendedAt != null) _Fact('Suspended on', Text(_date(user.suspendedAt))),
          const SizedBox(height: 8),
          if (!user.isMember)
            const Text(
              'Administrator accounts can’t be suspended here.',
              style: TextStyle(color: AppColors.muted, fontSize: 13),
            )
          else if (user.isSuspended)
            PrimaryButton(
              label: 'Reactivate account',
              loading: _busy,
              onPressed: () => _confirmReactivate(user),
            )
          else
            DangerButton(
              label: 'Suspend account',
              loading: _busy,
              onPressed: () => _confirmSuspend(user),
            ),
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
