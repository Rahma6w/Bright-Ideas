import 'dart:async';

import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../core/routes.dart';
import '../core/theme.dart';
import '../data/admin_repository.dart';
import '../data/api_client.dart';
import '../data/models/admin_user.dart';
import '../state/auth_controller.dart';
import '../widgets/app_buttons.dart';
import '../widgets/message_banner.dart';
import '../widgets/status_chip.dart';
import 'login_screen.dart';

/// Liste des comptes : recherche (nom ou e-mail), filtre par statut, chargement page par page.
/// Réservée aux administrateurs : le serveur refuse de toute façon les autres (403).
class AdminUsersScreen extends StatefulWidget {
  const AdminUsersScreen({super.key});

  @override
  State<AdminUsersScreen> createState() => _AdminUsersScreenState();
}

class _AdminUsersScreenState extends State<AdminUsersScreen> {
  final _search = TextEditingController();
  Timer? _debounce;
  String? _status;
  String? _role;
  List<AdminUser> _users = const [];
  int _page = 0;
  bool _hasMore = false;
  int _total = 0;
  bool _loading = true;
  bool _loadingMore = false;
  String? _error;
  // Numéro de la dernière demande : une réponse plus ancienne est ignorée.
  int _requestId = 0;

  bool get _isAdmin => context.read<AuthController>().user?.role == 'ADMIN';

  @override
  void initState() {
    super.initState();
    if (_isAdmin) _load();
  }

  @override
  void dispose() {
    _debounce?.cancel();
    _search.dispose();
    super.dispose();
  }

  Future<void> _load({int page = 0}) async {
    final id = ++_requestId;
    final repository = context.read<AdminRepository>();
    setState(() {
      if (page == 0) {
        _loading = true;
      } else {
        _loadingMore = true;
      }
      _error = null;
    });
    try {
      final result = await repository.listUsers(query: _search.text, status: _status, role: _role, page: page);
      if (!mounted || id != _requestId) return;
      setState(() {
        _users = page == 0 ? result.items : [..._users, ...result.items];
        _page = result.page;
        _hasMore = result.hasMore;
        _total = result.totalItems;
        _loading = false;
        _loadingMore = false;
      });
    } on ApiException catch (error) {
      if (!mounted || id != _requestId) return;
      if (error.statusCode == 401) {
        _backToSignIn();
        return;
      }
      setState(() {
        _error = error.message;
        _loading = false;
        _loadingMore = false;
      });
    }
  }

  void _backToSignIn() {
    Navigator.of(context).pushNamedAndRemoveUntil(
      AppRoutes.login,
      (route) => false,
      arguments: const LoginArguments(notice: 'Your session has ended. Please sign in again.'),
    );
  }

  void _onSearchChanged(String _) {
    // Recherche différée : on interroge le serveur 300 ms après la dernière frappe.
    _debounce?.cancel();
    _debounce = Timer(const Duration(milliseconds: 300), _load);
  }

  void _setStatus(String? status) {
    setState(() => _status = status);
    _load();
  }

  void _setRole(String? role) {
    setState(() => _role = role);
    _load();
  }

  Future<void> _open(AdminUser user) async {
    await Navigator.of(context).pushNamed(AppRoutes.adminUserDetail, arguments: user.id);
    // Au retour, le compte a peut-être changé d'état : on recharge la liste.
    if (mounted) await _load();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Users', style: TextStyle(fontWeight: FontWeight.w700)),
        backgroundColor: AppColors.page,
        foregroundColor: AppColors.navy,
        elevation: 0,
        scrolledUnderElevation: 0,
      ),
      body: SafeArea(child: _isAdmin ? _buildList() : _buildForbidden()),
    );
  }

  Widget _buildForbidden() {
    return const Padding(
      padding: EdgeInsets.all(24),
      child: MessageBanner.error('This area is for administrators.'),
    );
  }

  Widget _buildList() {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Padding(
          padding: const EdgeInsets.fromLTRB(16, 4, 16, 8),
          child: TextField(
            controller: _search,
            onChanged: _onSearchChanged,
            textInputAction: TextInputAction.search,
            decoration: InputDecoration(
              hintText: 'Search by name or email',
              prefixIcon: const Icon(Icons.search),
              filled: true,
              fillColor: AppColors.surface,
              contentPadding: const EdgeInsets.symmetric(vertical: 14),
              border: OutlineInputBorder(
                borderRadius: BorderRadius.circular(10),
                borderSide: const BorderSide(color: AppColors.border),
              ),
              enabledBorder: OutlineInputBorder(
                borderRadius: BorderRadius.circular(10),
                borderSide: const BorderSide(color: AppColors.border),
              ),
            ),
          ),
        ),
        Padding(
          padding: const EdgeInsets.symmetric(horizontal: 16),
          child: Wrap(
            spacing: 8,
            children: [
              for (final option in const [
                (null, 'All'),
                ('ACTIVE', 'Active'),
                ('SUSPENDED', 'Suspended'),
              ])
                ChoiceChip(
                  label: Text(option.$2),
                  selected: _status == option.$1,
                  onSelected: (_) => _setStatus(option.$1),
                ),
            ],
          ),
        ),
        Padding(
          padding: const EdgeInsets.fromLTRB(16, 0, 16, 0),
          child: Wrap(
            spacing: 8,
            children: [
              for (final option in const [
                (null, 'All roles'),
                ('MEMBER', 'Members'),
                ('ADMIN', 'Administrators'),
              ])
                ChoiceChip(
                  label: Text(option.$2),
                  selected: _role == option.$1,
                  onSelected: (_) => _setRole(option.$1),
                ),
            ],
          ),
        ),
        Expanded(child: _buildBody()),
      ],
    );
  }

  Widget _buildBody() {
    if (_loading && _users.isEmpty) {
      return const Center(child: CircularProgressIndicator());
    }
    if (_error != null) {
      return Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          children: [
            MessageBanner.error(_error!),
            const SizedBox(height: 12),
            SecondaryButton(label: 'Try again', onPressed: _load),
          ],
        ),
      );
    }
    if (_users.isEmpty) {
      final filtering = _search.text.trim().isNotEmpty || _status != null || _role != null;
      return Center(
        child: Text(
          filtering ? 'No users match your search.' : 'There are no accounts yet.',
          style: const TextStyle(color: AppColors.muted),
        ),
      );
    }
    return RefreshIndicator(
      onRefresh: _load,
      child: ListView.separated(
        physics: const AlwaysScrollableScrollPhysics(),
        padding: const EdgeInsets.all(16),
        itemCount: _users.length + 1,
        separatorBuilder: (_, __) => const SizedBox(height: 8),
        itemBuilder: (context, index) {
          if (index == _users.length) return _buildFooter();
          return _UserTile(user: _users[index], onTap: () => _open(_users[index]));
        },
      ),
    );
  }

  Widget _buildFooter() {
    return Column(
      children: [
        const SizedBox(height: 4),
        Text('${_users.length} of $_total users', style: const TextStyle(color: AppColors.muted, fontSize: 12)),
        if (_hasMore) ...[
          const SizedBox(height: 8),
          SecondaryButton(
            label: 'Load more',
            loading: _loadingMore,
            onPressed: () => _load(page: _page + 1),
          ),
        ],
      ],
    );
  }
}

class _UserTile extends StatelessWidget {
  const _UserTile({required this.user, required this.onTap});

  final AdminUser user;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return Material(
      color: AppColors.surface,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(12),
        side: const BorderSide(color: AppColors.border),
      ),
      child: InkWell(
        borderRadius: BorderRadius.circular(12),
        onTap: onTap,
        child: Padding(
          padding: const EdgeInsets.all(14),
          child: Row(
            children: [
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      user.isAdmin ? '${user.fullName} (admin)' : user.fullName,
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                      style: const TextStyle(fontWeight: FontWeight.w700),
                    ),
                    const SizedBox(height: 2),
                    Text(
                      user.email,
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                      style: const TextStyle(fontSize: 13, color: AppColors.muted),
                    ),
                  ],
                ),
              ),
              const SizedBox(width: 12),
              StatusChip(suspended: user.isSuspended),
            ],
          ),
        ),
      ),
    );
  }
}
