// Bright Ideas — Contrôleur d'état Provider (feed_controller) pour la session mobile.
import 'dart:async';

import 'package:flutter/foundation.dart';

import '../config/app_config.dart';
import '../config/categories.dart';
import '../models/post.dart';
import '../services/api_client.dart';
import '../services/bright_ideas_api.dart';

/// State of the home feed: the filters, the loaded ideas and the loading / error flags.
/// Ranking and filtering happen on the server; this class only asks for pages.
class FeedController extends ChangeNotifier {
  FeedController(this._api);

  final BrightIdeasApi _api;

  String sort = 'HOT';
  String timeRange = 'ALL'; // the Figma design says 'WEEK'; 'ALL' shows older ideas too
  String category = allCategories;
  String search = '';

  List<Post> items = const [];
  int total = 0;
  bool hasMore = false;
  bool isLoading = false;
  bool isLoadingMore = false;
  String? error;
  String? loadMoreError;

  int _requestId = 0; // a newer request makes older answers obsolete
  Timer? _debounce;

  /// Loads the first page with the current filters.
  Future<void> load() async {
    final id = ++_requestId;
    isLoading = true;
    isLoadingMore = false;
    error = null;
    loadMoreError = null;
    notifyListeners();
    try {
      final page = await _api.feed(
        sort: sort,
        timeRange: timeRange,
        category: category,
        search: search,
        limit: AppConfig.feedPageSize,
      );
      if (id == _requestId) {
        items = page.items;
        total = page.total;
        hasMore = page.hasMore;
      }
    } on ApiException catch (exception) {
      if (id == _requestId) {
        items = const [];
        total = 0;
        hasMore = false;
        error = exception.message;
      }
    }
    if (id != _requestId) return;
    isLoading = false;
    notifyListeners();
  }

  /// Loads the next page and appends it.
  Future<void> loadMore() async {
    if (isLoading || isLoadingMore || !hasMore) return;
    final id = _requestId;
    isLoadingMore = true;
    loadMoreError = null;
    notifyListeners();
    try {
      final page = await _api.feed(
        sort: sort,
        timeRange: timeRange,
        category: category,
        search: search,
        offset: items.length,
        limit: AppConfig.feedPageSize,
      );
      if (id == _requestId) {
        items = [...items, ...page.items];
        total = page.total;
        hasMore = page.hasMore;
      }
    } on ApiException catch (exception) {
      if (id == _requestId) loadMoreError = exception.message;
    }
    if (id != _requestId) return;
    isLoadingMore = false;
    notifyListeners();
  }

  /// An idea changed (reaction, save, reply): update its card without reloading the feed.
  void replacePost(Post post) {
    final index = items.indexWhere((item) => item.postId == post.postId);
    if (index < 0) return;
    items = [...items]..[index] = post;
    notifyListeners();
  }

  // Méthode setSort : traite cette action ou construit l'interface.
  void setSort(String value) {
    if (value == sort) return;
    sort = value;
    load();
  }

  // Méthode setTimeRange : traite cette action ou construit l'interface.
  void setTimeRange(String value) {
    if (value == timeRange) return;
    timeRange = value;
    load();
  }

  // Méthode setCategory : traite cette action ou construit l'interface.
  void setCategory(String value) {
    if (value == category) return;
    category = value;
    load();
  }

  /// Waits until the person stops typing, so each letter does not become a request.
  void setSearch(String value) {
    if (value.trim() == search.trim()) return;
    search = value;
    _debounce?.cancel();
    _debounce = Timer(const Duration(milliseconds: 350), load);
  }

  @override
  // Méthode dispose : traite cette action ou construit l'interface.
  void dispose() {
    _debounce?.cancel();
    super.dispose();
  }
}
