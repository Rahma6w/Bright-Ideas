// Bright Ideas — Contrôleur d'état Provider (saved_controller) pour la session mobile.
import 'package:flutter/foundation.dart';

import '../models/post.dart';
import '../services/api_client.dart';
import '../services/bright_ideas_api.dart';

/// The member's saved ideas (the "Saved" tab).
class SavedController extends ChangeNotifier {
  SavedController(this._api);

  final BrightIdeasApi _api;

  List<Post> items = const [];
  bool isLoading = false;
  bool loaded = false;
  String? error;
  int _requestId = 0;

  // Méthode load : traite cette action ou construit l'interface.
  Future<void> load() async {
    final id = ++_requestId;
    isLoading = true;
    error = null;
    notifyListeners();
    try {
      final posts = await _api.savedPosts();
      if (id == _requestId) {
        items = posts;
        loaded = true;
      }
    } on ApiException catch (exception) {
      if (id == _requestId) error = exception.message;
    }
    if (id != _requestId) return;
    isLoading = false;
    notifyListeners();
  }

  /// Forget everything (signed out).
  void reset() {
    _requestId++;
    items = const [];
    isLoading = false;
    loaded = false;
    error = null;
    notifyListeners();
  }

  /// An idea changed somewhere else in the app: keep this list in step.
  void apply(Post post) {
    final index = items.indexWhere((item) => item.postId == post.postId);
    if (post.saved) {
      if (index >= 0) {
        items = [...items]..[index] = post;
      } else if (loaded) {
        items = [post, ...items];
      }
    } else if (index >= 0) {
      items = [...items]..removeAt(index);
    }
    notifyListeners();
  }
}
