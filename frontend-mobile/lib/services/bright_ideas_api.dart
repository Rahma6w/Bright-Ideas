// Bright Ideas — Service réseau Flutter (bright_ideas_api) communiquant avec l'API REST.
import '../config/app_config.dart';
import '../config/categories.dart';
import '../models/comment.dart';
import '../models/credits.dart';
import '../models/post.dart';
import '../models/user.dart';
import 'api_client.dart';
import 'package:image_picker/image_picker.dart';
/// One method per endpoint, named like frontend-web/src/api.js. Screens never build URLs themselves.
class BrightIdeasApi {
  BrightIdeasApi(this._client);
  final ApiClient _client;

  static String _id(String value) => Uri.encodeComponent(value);

  // Authentication
  Future<AuthResponse> login({required String email, required String password}) async {
    final json = await _client.post('/auth/login', body: {'email': email, 'password': password});
    return AuthResponse.fromJson(json as Map<String, dynamic>);
  }

  Future<AuthResponse> register({
    required String name,
    required String username,
    required String email,
    required String password,
  }) async {
    final json = await _client.post('/auth/register', body: {
      'name': name,
      'username': username,
      'email': email,
      'password': password,
    });
    return AuthResponse.fromJson(json as Map<String, dynamic>);
  }

  // Méthode me : traite cette action ou construit l'interface.
  Future<AppUser> me() async {
    final json = await _client.get('/auth/me');
    return AppUser.fromJson(json as Map<String, dynamic>);
  }

  // Sparks (credits and gifts)
  Future<Catalog> creditsCatalog() async {
    final json = await _client.get('/credits/catalog');
    return Catalog.fromJson(json as Map<String, dynamic>);
  }

  // Méthode creditsSummary : traite cette action ou construit l'interface.
  Future<CreditSummary> creditsSummary() async {
    final json = await _client.get('/credits/summary');
    return CreditSummary.fromJson(json as Map<String, dynamic>);
  }

  /// Demo purchase: no payment is collected.
  Future<CreditSummary> buySparks(String packId) async {
    final json = await _client.post('/credits/purchase', body: {'packId': packId});
    return CreditSummary.fromJson(json as Map<String, dynamic>);
  }

  /// Gift to an idea ([postId]) or to a member ([recipientUsername]); exactly one of the two.
  Future<GiftResult> sendGift({required String gift, String? postId, String? recipientUsername, String? note}) async {
    final json = await _client.post('/credits/gifts', body: {
      'gift': gift,
      if (postId != null) 'postId': postId,
      if (recipientUsername != null) 'recipientUsername': recipientUsername,
      if (note != null && note.trim().isNotEmpty) 'note': note.trim(),
    });
    return GiftResult.fromJson(json as Map<String, dynamic>);
  }

  // Méthode postGifts : traite cette action ou construit l'interface.
  Future<PostGifts> postGifts(String postId) async {
    final json = await _client.get('/credits/posts/${_id(postId)}/gifts');
    return PostGifts.fromJson(json as Map<String, dynamic>);
  }

  // Home feed
  Future<FeedPage> feed({
    required String sort,
    required String timeRange,
    required String category,
    required String search,
    int offset = 0,
    int limit = AppConfig.feedPageSize,
  }) async {
    final query = <String, String>{
      'sort': sort,
      'timeRange': timeRange,
      'search': search.trim(),
      'offset': '$offset',
      'limit': '$limit',
      if (category != allCategories) 'category': category,
    };
    final json = await _client.get('/feed', query: query);
    return FeedPage.fromJson(json as Map<String, dynamic>);
  }

  // Méthode post : traite cette action ou construit l'interface.
  Future<Post> post(String postId) async {
    final json = await _client.get('/posts/${_id(postId)}');
    return Post.fromJson(json as Map<String, dynamic>);
  }

  // Reactions: one per member and idea. The same type again removes it; the other type replaces it.
  Future<Post> react(String postId, String type) async {
    final json = await _client.put('/posts/${_id(postId)}/reaction', body: {'type': type});
    return Post.fromJson(json as Map<String, dynamic>);
  }

  // Méthode removeReaction : traite cette action ou construit l'interface.
  Future<Post> removeReaction(String postId) async {
    final json = await _client.delete('/posts/${_id(postId)}/reaction');
    return Post.fromJson(json as Map<String, dynamic>);
  }

  // Saved ideas
  Future<List<Post>> savedPosts() async {
    final json = await _client.get('/saved');
    return (json as List<dynamic>).map((item) => Post.fromJson(item as Map<String, dynamic>)).toList();
  }

  Future<void> savePost(String postId) => _client.put('/posts/${_id(postId)}/save');

  Future<void> unsavePost(String postId) => _client.delete('/posts/${_id(postId)}/save');

  // Replies
  Future<Comment> createComment(String postId, String body) async {
    final json = await _client.post('/posts/${_id(postId)}/comments', body: {'body': body});
    return Comment.fromJson(json as Map<String, dynamic>);
  }

  Future<List<Comment>> comments(String postId) async {
    final json = await _client.get('/posts/${_id(postId)}/comments');
    return (json as List<dynamic>).map((item) => Comment.fromJson(item as Map<String, dynamic>)).toList();
  }

  static List<Map<String, dynamic>> _maps(Object? json) => (json as List<dynamic>).cast<Map<String, dynamic>>();
  static Map<String, dynamic> _map(Object? json) => json as Map<String, dynamic>;

  // Your own ideas (drafts and published): create, edit, delete
  Future<List<Post>> myPosts() async {
    final json = await _client.get('/posts/mine');
    return (json as List<dynamic>).map((item) => Post.fromJson(item as Map<String, dynamic>)).toList();
  }

  Future<Post> createPost(Map<String, dynamic> body) async => Post.fromJson(_map(await _client.post('/posts', body: body)));

  Future<Post> updatePost(String postId, Map<String, dynamic> body) async =>
      Post.fromJson(_map(await _client.put('/posts/${_id(postId)}', body: body)));

  Future<void> deletePost(String postId) => _client.delete('/posts/${_id(postId)}');

  /// Uploads a picture or video taken or chosen on the phone. Returns its address ("/uploads/...").
    Future<String> uploadFile(XFile file) async {
      final json = _map(await _client.upload('/media', file));
    return json['url'] as String;
  }

  // Profile and badges
  Future<AppUser> updateProfile({required String name, required String bio, required String location, String? avatarUrl}) async {
    final json = await _client.put('/users/me', body: {'name': name, 'bio': bio, 'location': location, 'avatarUrl': avatarUrl});
    return AppUser.fromJson(_map(json));
  }

  Future<List<Map<String, dynamic>>> myBadges() async => _maps(await _client.get('/users/me/badges'));

  /// Up to 3 earned badges to show on the profile. Returns the refreshed list.
  Future<List<Map<String, dynamic>>> setDisplayedBadges(List<String> names) async =>
      _maps(await _client.put('/users/me/badges/display', body: {'badges': names}));

  // Messages (private and group conversations)
  Future<List<Map<String, dynamic>>> conversations() async => _maps(await _client.get('/conversations'));

  Future<Map<String, dynamic>> openConversation(String userId) async => _map(await _client.post('/conversations', body: {'userId': userId}));

  Future<Map<String, dynamic>> createGroup(String title, List<String> memberIds) async =>
      _map(await _client.post('/conversations/groups', body: {'title': title, 'memberIds': memberIds}));

  Future<List<Map<String, dynamic>>> messages(String conversationId, {String? since}) async =>
      _maps(await _client.get('/conversations/${_id(conversationId)}/messages', query: since == null ? null : {'since': since}));

  Future<Map<String, dynamic>> sendMessage(String conversationId, String body) async =>
      _map(await _client.post('/conversations/${_id(conversationId)}/messages', body: {'body': body}));

  Future<void> markConversationRead(String conversationId) => _client.post('/conversations/${_id(conversationId)}/read');

  Future<List<Map<String, dynamic>>> contacts(String search) async =>
      _maps(await _client.get('/conversations/contacts', query: {'search': search}));

  /// Real-time channel: each pushed line of text (see MessageStream).
  Stream<String> messageLines() => _client.lines('/conversations/stream');

  // Reports
  Future<void> reportPost(String postId, String reason, String details) =>
      _client.post('/posts/${_id(postId)}/reports', body: {'reason': reason, if (details.trim().isNotEmpty) 'details': details.trim()});

  Future<void> reportProfile(String userId, String reason, String details) =>
      _client.post('/users/${_id(userId)}/reports', body: {'reason': reason, if (details.trim().isNotEmpty) 'details': details.trim()});

  // Delete my account
  Future<void> deleteAccount(String password, String confirmation) =>
      _client.post('/account/delete', body: {'password': password, 'confirmation': confirmation});

  // Staff tools (ADMIN only)
  Future<Map<String, dynamic>> adminUsers(String query) async =>
      _map(await _client.get('/admin/users', query: {'query': query, 'size': '30'}));

  Future<void> suspendUser(String userId) => _client.post('/admin/users/${_id(userId)}/suspend');

  Future<void> reactivateUser(String userId) => _client.post('/admin/users/${_id(userId)}/reactivate');

  Future<Map<String, dynamic>> adminPosts(String query) async =>
      _map(await _client.get('/admin/posts', query: {'query': query, 'size': '30'}));

  Future<void> hidePost(String postId) => _client.post('/admin/posts/${_id(postId)}/hide');

  Future<void> restorePost(String postId) => _client.post('/admin/posts/${_id(postId)}/restore');

  Future<Map<String, dynamic>> adminHistory() async => _map(await _client.get('/admin/history', query: {'size': '30'}));

  // Other members' profiles and the workbench
  Future<Map<String, dynamic>> profile(String userId) async => _map(await _client.get('/users/${_id(userId)}'));

  Future<List<Post>> userPosts(String userId) async {
    final json = await _client.get('/users/${_id(userId)}/posts');
    return (json as List<dynamic>).map((item) => Post.fromJson(item as Map<String, dynamic>)).toList();
  }

  Future<List<Map<String, dynamic>>> userProjects(String userId) async => _maps(await _client.get('/users/${_id(userId)}/projects'));

  /// type: PROTOTYPE or FIELD_NOTES.
  Future<void> createProject({required String title, required String description, required String type}) =>
      _client.post('/projects', body: {'title': title, 'description': description, 'type': type});

  Future<void> deleteProject(String projectId) => _client.delete('/projects/${_id(projectId)}');

  // Forgotten password
  Future<void> forgotPassword(String email) => _client.post('/auth/forgot-password', body: {'email': email});

  Future<void> resetPassword(String token, String password) => _client.post('/auth/reset-password', body: {'token': token, 'password': password});

  // "Realise an idea" with a team
  Future<Map<String, dynamic>?> realisation(String postId) async {
    try {
      return _map(await _client.get('/posts/${_id(postId)}/realisation'));
    } on ApiException catch (problem) {
      if (problem.statusCode == 404) return null;
      rethrow;
    }
  }

  Future<Map<String, dynamic>> startRealisation(String postId, List<String> memberIds) async =>
      _map(await _client.post('/posts/${_id(postId)}/realisation', body: {'memberIds': memberIds}));

  /// Leader only: put a realised team back "in progress".
  Future<void> reopenTeam(String postId) => _client.post('/teams/${_id(postId)}/reopen');
  /// Leader only: delete the team space (the idea and the team chat stay).
  Future<void> deleteTeam(String postId) => _client.delete('/teams/${_id(postId)}');

  Future<void> completeRealisation(String postId) => _client.post('/posts/${_id(postId)}/realisation/complete');

  // Who reacted / gift givers / notifications
  Future<List<Map<String, dynamic>>> reactors(String postId) async => _maps(await _client.get('/posts/${_id(postId)}/reactions'));
  Future<List<Map<String, dynamic>>> giftGivers(String postId) async => _maps(await _client.get('/posts/${_id(postId)}/gift-givers'));
  Future<List<Map<String, dynamic>>> notifications() async => _maps(await _client.get('/notifications'));
  Future<int> notificationCount() async => (_map(await _client.get('/notifications/unread-count'))['count'] as num).toInt();
  /// How many badge notifications are still unread (the counter next to "Reputation and badges").
  Future<int> unreadBadgeCount() async => ((_map(await _client.get('/notifications/unread-count'))['badges'] as num?) ?? 0).toInt();
  Future<void> markBadgeNotificationsRead() => _client.post('/notifications/read-badges');
  Future<void> markAllNotificationsRead() => _client.post('/notifications/read-all');
  Future<void> markNotificationRead(String id) => _client.post('/notifications/${_id(id)}/read');

  // Team space
  Future<List<Map<String, dynamic>>> teams() async => _maps(await _client.get('/teams'));
  Future<Map<String, dynamic>> teamSpace(String postId) async => _map(await _client.get('/teams/${_id(postId)}'));
  Future<Map<String, dynamic>> addTeamItem(String postId, Map<String, dynamic> item) async =>
      _map(await _client.post('/teams/${_id(postId)}/items', body: item));
  Future<Map<String, dynamic>> editTeamItem(String postId, String itemId, Map<String, dynamic> changes) async =>
      _map(await _client.patch('/teams/${_id(postId)}/items/${_id(itemId)}', body: changes));
  Future<void> deleteTeamItem(String postId, String itemId) => _client.delete('/teams/${_id(postId)}/items/${_id(itemId)}');
  Future<void> saveTeamNote(String postId, String content) => _client.put('/teams/${_id(postId)}/note', body: {'content': content});

  // Settings
  Future<void> changePassword(String currentPassword, String newPassword) =>
      _client.post('/account/password', body: {'currentPassword': currentPassword, 'newPassword': newPassword});
}
