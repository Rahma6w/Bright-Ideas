// Bright Ideas — Écran Flutter (feed_screen) de l'application mobile Android.
import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../config/app_theme.dart';
import '../config/categories.dart';
import '../state/feed_controller.dart';
import '../widgets/mural_art.dart';
import '../widgets/notification_bell.dart';
import '../widgets/pill.dart';
import '../widgets/post_card.dart';
import '../widgets/state_messages.dart';
import 'post_detail_screen.dart';

/// "Home feed" (figma 02 · Home feed / Mobile): hero, sort pills, time range, category chips, search and the ideas.
class FeedScreen extends StatefulWidget {
  const FeedScreen({super.key});

  @override
  State<FeedScreen> createState() => _FeedScreenState();
}

// Classe _FeedScreenState : gère l'affichage ou la logique associée.
class _FeedScreenState extends State<FeedScreen> {
  final ScrollController _scroll = ScrollController();
  final TextEditingController _search = TextEditingController();

  @override
  // Méthode initState : traite cette action ou construit l'interface.
  void initState() {
    super.initState();
    _scroll.addListener(_loadMoreNearTheEnd);
  }

  @override
  // Méthode dispose : traite cette action ou construit l'interface.
  void dispose() {
    _scroll.dispose();
    _search.dispose();
    super.dispose();
  }

  // Méthode _loadMoreNearTheEnd : traite cette action ou construit l'interface.
  void _loadMoreNearTheEnd() {
    if (_scroll.position.pixels > _scroll.position.maxScrollExtent - 320) {
      context.read<FeedController>().loadMore();
    }
  }

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    final feed = context.watch<FeedController>();
    return SafeArea(
      bottom: false,
      child: RefreshIndicator(
        onRefresh: feed.load,
        child: ListView.builder(
          controller: _scroll,
          physics: const AlwaysScrollableScrollPhysics(),
          padding: const EdgeInsets.fromLTRB(16, 8, 16, 24),
          itemCount: feed.items.length + 2,
          itemBuilder: (context, index) {
            if (index == 0) return _Header(searchController: _search);
            if (index == feed.items.length + 1) return _Footer(feed: feed);
            final post = feed.items[index - 1];
            return Padding(
              padding: const EdgeInsets.only(bottom: 16),
              child: PostCard(
                post: post,
                onTap: () => Navigator.of(context).push(
                  MaterialPageRoute<void>(builder: (_) => PostDetailScreen(post: post)),
                ),
              ),
            );
          },
        ),
      ),
    );
  }
}

// Classe _Header : gère l'affichage ou la logique associée.
class _Header extends StatelessWidget {
  const _Header({required this.searchController});
  final TextEditingController searchController;

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    final feed = context.watch<FeedController>();
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Row(
          children: [
            IconButton(
              tooltip: 'Menu',
              icon: const Icon(Icons.menu, color: AppColors.heading),
              onPressed: () => Scaffold.of(context).openDrawer(),
            ),
            const Spacer(),
            const NotificationBell(),
          ],
        ),
        const SizedBox(height: 8),
        ClipRRect(
          borderRadius: BorderRadius.circular(18),
          child: Container(
            width: double.infinity,
            decoration: const BoxDecoration(color: AppColors.banner),
            child: Stack(
              children: [
                const Positioned(right: -10, bottom: -6, width: 190, child: MuralArt(opacity: 0.9)),
                Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    Row(
                      children: const [
                        Expanded(flex: 46, child: SizedBox(height: 5, child: ColoredBox(color: Color(0xFF6A35C9)))),
                        Expanded(flex: 29, child: SizedBox(height: 5, child: ColoredBox(color: Color(0xFFF5B82E)))),
                        Expanded(flex: 25, child: SizedBox(height: 5, child: ColoredBox(color: Color(0xFFE8449A)))),
                      ],
                    ),
                    const Padding(
                      padding: EdgeInsets.fromLTRB(20, 18, 20, 22),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text(
                            'THE FUTURE IS A GROUP PROJECT',
                            style: TextStyle(color: AppColors.primary, fontWeight: FontWeight.w700, fontSize: 11, letterSpacing: 0.6),
                          ),
                          SizedBox(height: 12),
                          Text(
                            'What should exist next?',
                            style: TextStyle(color: AppColors.heading, fontWeight: FontWeight.w800, fontSize: 32, height: 1.15),
                          ),
                          SizedBox(height: 12),
                          Text(
                            'Big possibilities start with small conversations.',
                            style: TextStyle(color: AppColors.muted, fontSize: 15),
                          ),
                        ],
                      ),
                    ),
                  ],
                ),
              ],
            ),
          ),
        ),
        const SizedBox(height: 16),
        TextField(
          controller: searchController,
          textInputAction: TextInputAction.search,
          onChanged: feed.setSearch,
          decoration: AppTheme.inputDecoration(
            hint: 'Search ideas',
            prefix: const Icon(Icons.search, color: AppColors.muted),
            suffix: ValueListenableBuilder<TextEditingValue>(
              valueListenable: searchController,
              builder: (context, value, _) => value.text.isEmpty
                  ? const SizedBox.shrink()
                  : IconButton(
                      tooltip: 'Clear search',
                      icon: const Icon(Icons.close),
                      onPressed: () {
                        searchController.clear();
                        feed.setSearch('');
                      },
                    ),
            ),
          ),
        ),
        const SizedBox(height: 14),
        Row(
          children: [
            for (final option in sortOptions) ...[
              Pill(label: option.label, selected: feed.sort == option.id, onTap: () => feed.setSort(option.id)),
              const SizedBox(width: 8),
            ],
            const SizedBox(width: 4),
            DropdownButtonHideUnderline(
              child: DropdownButton<String>(
                value: feed.timeRange,
                isDense: true,
                icon: const Icon(Icons.expand_more, size: 18, color: AppColors.muted),
                style: const TextStyle(color: AppColors.muted, fontSize: 13, fontFamily: 'InstrumentSans'),
                items: [
                  for (final range in timeRanges) DropdownMenuItem<String>(value: range.id, child: Text(range.label)),
                ],
                onChanged: (value) {
                  if (value != null) feed.setTimeRange(value);
                },
              ),
            ),
          ],
        ),
        const SizedBox(height: 12),
        SingleChildScrollView(
          scrollDirection: Axis.horizontal,
          child: Row(
            children: [
              for (final filter in categoryFilters) ...[
                Pill(
                  label: filter.label,
                  selected: feed.category == filter.id,
                  onTap: () => feed.setCategory(filter.id),
                ),
                const SizedBox(width: 8),
              ],
            ],
          ),
        ),
        const SizedBox(height: 16),
      ],
    );
  }
}

// Classe _Footer : gère l'affichage ou la logique associée.
class _Footer extends StatelessWidget {
  const _Footer({required this.feed});
  final FeedController feed;

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    if (feed.isLoading || feed.isLoadingMore) return const Loading();
    if (feed.error != null) return ErrorMessage(message: feed.error!, onRetry: feed.load);
    if (feed.loadMoreError != null) return ErrorMessage(message: feed.loadMoreError!, onRetry: feed.loadMore);
    if (feed.items.isEmpty) {
      return const EmptyMessage(
        title: 'No ideas found',
        text: 'Try another category or time range, or search for something else.',
      );
    }
    if (!feed.hasMore) {
      return const Padding(
        padding: EdgeInsets.all(16),
        child: Center(child: Text('You are all caught up.', style: TextStyle(color: AppColors.muted))),
      );
    }
    return const SizedBox(height: 24);
  }
}
