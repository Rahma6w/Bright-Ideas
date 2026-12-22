import 'api_client.dart';
import 'models/admin_publication.dart';
import 'models/admin_user.dart';

/// Une fonction par route /api/admin/users. Les écrans n'envoient jamais de requêtes eux-mêmes.
class AdminRepository {
  const AdminRepository(this._api);

  final ApiClient _api;

  /// Adresse de la liste : /api/admin/users?query=...&status=...&page=...&size=...
  static String usersPath({String query = '', String? status, String? role, int page = 0, int size = 20}) {
    final text = query.trim();
    return Uri(
      path: '/api/admin/users',
      queryParameters: {
        if (text.isNotEmpty) 'query': text,
        if (status != null && status.isNotEmpty) 'status': status,
        if (role != null && role.isNotEmpty) 'role': role,
        'page': '$page',
        'size': '$size',
      },
    ).toString();
  }

  Future<AdminUserPage> listUsers({String query = '', String? status, String? role, int page = 0}) async {
    final data = await _api.get(usersPath(query: query, status: status, role: role, page: page));
    return AdminUserPage.fromJson(_asMap(data));
  }

  Future<AdminUser> getUser(String id) async {
    return AdminUser.fromJson(_asMap(await _api.get('/api/admin/users/$id')));
  }

  Future<AdminUser> suspend(String id) async {
    return AdminUser.fromJson(_asMap(await _api.post('/api/admin/users/$id/suspend')));
  }

  Future<AdminUser> reactivate(String id) async {
    return AdminUser.fromJson(_asMap(await _api.post('/api/admin/users/$id/reactivate')));
  }

  /// Adresse de la liste des publications : filtres ajoutés seulement s'ils sont remplis.
  static String publicationsPath({String query = '', String? category, String? status, int page = 0, int size = 20}) {
    final text = query.trim();
    return Uri(
      path: '/api/admin/publications',
      queryParameters: {
        if (text.isNotEmpty) 'query': text,
        if (category != null && category.isNotEmpty) 'category': category,
        if (status != null && status.isNotEmpty) 'status': status,
        'page': '$page',
        'size': '$size',
      },
    ).toString();
  }

  Future<AdminPublicationPage> listPublications({
    String query = '',
    String? category,
    String? status,
    int page = 0,
  }) async {
    final data = await _api.get(publicationsPath(query: query, category: category, status: status, page: page));
    return AdminPublicationPage.fromJson(_asMap(data));
  }

  Future<List<String>> categories() async {
    final data = await _api.get('/api/admin/publications/categories');
    if (data is List) return data.map((item) => item.toString()).toList();
    throw const ApiException('Unexpected response from the server.');
  }

  Future<AdminPublication> getPublication(String id) async {
    return AdminPublication.fromJson(_asMap(await _api.get('/api/admin/publications/$id')));
  }

  Future<AdminPublication> hidePublication(String id) async {
    return AdminPublication.fromJson(_asMap(await _api.post('/api/admin/publications/$id/hide')));
  }

  Future<AdminPublication> restorePublication(String id) async {
    return AdminPublication.fromJson(_asMap(await _api.post('/api/admin/publications/$id/restore')));
  }

  Map<String, dynamic> _asMap(Object? data) {
    if (data is Map<String, dynamic>) return data;
    throw const ApiException('Unexpected response from the server.');
  }
}
