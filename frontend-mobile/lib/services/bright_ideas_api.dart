import '../config/app_config.dart';
import '../config/categories.dart';
import '../models/comment.dart';
import '../models/post.dart';
import '../models/user.dart';
import 'api_client.dart';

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

  Future<AppUser> me() async {
    final json = await _client.get('/auth/me');
    return AppUser.fromJson(json as Map<String, dynamic>);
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

  Future<Post> post(String postId) async {
    final json = await _client.get('/posts/${_id(postId)}');
    return Post.fromJson(json as Map<String, dynamic>);
  }

  // Reactions: one per member and idea. The same type again removes it; the other type replaces it.
  Future<Post> react(String postId, String type) async {
    final json = await _client.put('/posts/${_id(postId)}/reaction', body: {'type': type});
    return Post.fromJson(json as Map<String, dynamic>);
  }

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
}
