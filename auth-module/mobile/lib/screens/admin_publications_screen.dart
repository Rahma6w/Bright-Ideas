import 'dart:async';

import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../core/routes.dart';
import '../core/theme.dart';
import '../data/admin_repository.dart';
import '../data/api_client.dart';
import '../data/models/admin_publication.dart';
import '../state/auth_controller.dart';
import '../widgets/app_buttons.dart';
import '../widgets/message_banner.dart';
import '../widgets/status_chip.dart';
import 'login_screen.dart';

/// Liste des publications : recherche (titre ou description), filtre par catégorie et par état
/// de modération, chargement page par page. Réservée aux administrateurs (le serveur refuse les autres).
class AdminPublicationsScreen extends StatefulWidget {
  const AdminPublicationsScreen({super.key});

  @override
  State<AdminPublicationsScreen> createState() => _AdminPublicationsScreenState();
}

class _AdminPublicationsScreenState extends State<AdminPublicationsScreen> {
  final _search = TextEditingController();
  Timer? _debounce;
  String _category = ''; // '' = toutes les catégories
  String? _status; // null = visibles et masquées
  List<String> _categories = const [];
  List<AdminPublication> _items = const [];
  int _page = 0;
  bool _hasMore = false;
  int _total = 0;
  bool _loading = true;
  bool _loadingMore = false;
  String? _error;
  int _requestId = 0;

  bool get _isAdmin => context.read<AuthController>().user?.role == 'ADMIN';

  @override
  void initState() {
    super.initState();
    if (_isAdmin) {
      _loadCategories();
      _load();
    }
  }

  @override
  void dispose() {
    _debounce?.cancel();
    _search.dispose();
    super.dispose();
  }

  // Les catégories servent seulement au filtre : une erreur ici ne bloque pas la liste.
  Future<void> _loadCategories() async {
    final repository = context.read<AdminRepository>();
    try {
      final categories = await repository.categories();
      if (mounted) setState(() => _categories = categories);
    } on ApiException {
      // Le filtre de catégorie reste simplement vide.
    }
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
      final result = await repository.listPublications(
        query: _search.text,
        category: _category,
        status: _status,
        page: page,
      );
      if (!mounted || id != _requestId) return;
      setState(() {
        _items = page == 0 ? result.items : [..._items, ...result.items];
        _page = result.page;
        _hasMore = result.hasMore;
        _total = result.totalItems;
        _loading = false;
        _loadingMore = false;
      });
    } on ApiException catch (error) {
      if (!mounted || id != _requestId) return;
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
        _loading = false;
        _loadingMore = false;
      });
    }
  }

  void _onSearchChanged(String _) {
    _debounce?.cancel();
    _debounce = Timer(const Duration(milliseconds: 300), _load);
  }

  Future<void> _open(AdminPublication item) async {
    await Navigator.of(context).pushNamed(AppRoutes.adminPublicationDetail, arguments: item.id);
    // Au retour, la publication a peut-être été masquée ou rétablie : on recharge la liste.
    if (mounted) await _load();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Publications', style: TextStyle(fontWeight: FontWeight.w700)),
        backgroundColor: AppColors.page,
        foregroundColor: AppColors.navy,
        elevation: 0,
        scrolledUnderElevation: 0,
      ),
      body: SafeArea(
        child: _isAdmin
            ? _buildContent()
            : const Padding(
                padding: EdgeInsets.all(24),
                child: MessageBanner.error('This area is for administrators.'),
              ),
      ),
    );
  }

  Widget _buildContent() {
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
              hintText: 'Search by title or description',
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
                ('VISIBLE', 'Visible'),
                ('HIDDEN', 'Hidden'),
              ])
                ChoiceChip(
                  label: Text(option.$2),
                  selected: _status == option.$1,
                  onSelected: (_) {
                    setState(() => _status = option.$1);
                    _load();
                  },
                ),
            ],
          ),
        ),
        if (_categories.isNotEmpty)
          Padding(
            padding: const EdgeInsets.fromLTRB(16, 4, 16, 0),
            child: DropdownButton<String>(
              isExpanded: true,
              value: _category,
              items: [
                const DropdownMenuItem(value: '', child: Text('All categories')),
                for (final name in _categories) DropdownMenuItem(value: name, child: Text(name)),
              ],
              onChanged: (value) {
                setState(() => _category = value ?? '');
                _load();
              },
            ),
          ),
        Expanded(child: _buildBody()),
      ],
    );
  }

  Widget _buildBody() {
    if (_loading && _items.isEmpty) {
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
    if (_items.isEmpty) {
      final filtering = _search.text.trim().isNotEmpty || _category.isNotEmpty || _status != null;
      return Center(
        child: Text(
          filtering ? 'No publications match your search.' : 'There are no publications yet.',
          style: const TextStyle(color: AppColors.muted),
        ),
      );
    }
    return RefreshIndicator(
      onRefresh: _load,
      child: ListView.separated(
        physics: const AlwaysScrollableScrollPhysics(),
        padding: const EdgeInsets.all(16),
        itemCount: _items.length + 1,
        separatorBuilder: (_, __) => const SizedBox(height: 8),
        itemBuilder: (context, index) {
          if (index == _items.length) return _buildFooter();
          return _PublicationTile(item: _items[index], onTap: () => _open(_items[index]));
        },
      ),
    );
  }

  Widget _buildFooter() {
    return Column(
      children: [
        const SizedBox(height: 4),
        Text('${_items.length} of $_total publications', style: const TextStyle(color: AppColors.muted, fontSize: 12)),
        if (_hasMore) ...[
          const SizedBox(height: 8),
          SecondaryButton(label: 'Load more', loading: _loadingMore, onPressed: () => _load(page: _page + 1)),
        ],
      ],
    );
  }
}

class _PublicationTile extends StatelessWidget {
  const _PublicationTile({required this.item, required this.onTap});

  final AdminPublication item;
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
                    Text(item.title, maxLines: 1, overflow: TextOverflow.ellipsis, style: const TextStyle(fontWeight: FontWeight.w700)),
                    const SizedBox(height: 2),
                    Text(
                      item.authorName ?? 'Unknown author',
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                      style: const TextStyle(fontSize: 13, color: AppColors.muted),
                    ),
                    if (item.category != null) ...[
                      const SizedBox(height: 2),
                      Text(item.category!, style: const TextStyle(fontSize: 12, color: AppColors.muted)),
                    ],
                  ],
                ),
              ),
              const SizedBox(width: 12),
              StatusChip(suspended: item.hidden, activeLabel: 'Visible', suspendedLabel: 'Hidden'),
            ],
          ),
        ),
      ),
    );
  }
}
