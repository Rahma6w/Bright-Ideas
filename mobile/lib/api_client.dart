import 'dart:convert';

import 'package:http/http.dart' as http;

import 'config.dart';
import 'models.dart';

/// Every error of the API looks like { "message": "...", "errors": { "field": "message" } }.
class ApiException implements Exception {
  ApiException(this.message, {this.status = 0, this.errors = const <String, String>{}});
  final String message;
  final int status;
  final Map<String, String> errors;

  @override
  String toString() => message;
}

/// Calls used by the Create idea page only. Teammates add their own calls for their pages.
class ApiClient {
  ApiClient._();
  static final ApiClient instance = ApiClient._();

  /// The JWT token, sent as "Authorization: Bearer <token>".
  /// In this standalone version it is filled by dev_session.dart; in the merged app the login page sets it.
  String? token;

  Uri _uri(String path) => Uri.parse('$apiUrl$path');

  Future<http.Response> _send(http.BaseRequest request) async {
    if (token != null) request.headers['Authorization'] = 'Bearer $token';
    try {
      final http.StreamedResponse streamed = await request.send().timeout(const Duration(seconds: 30));
      return await http.Response.fromStream(streamed);
    } catch (_) {
      throw ApiException('We can’t reach the server. Please check that the backend is running.');
    }
  }

  dynamic _finish(http.Response response) {
    dynamic decoded;
    if (response.bodyBytes.isNotEmpty) {
      try {
        decoded = jsonDecode(utf8.decode(response.bodyBytes));
      } catch (_) {
        decoded = null;
      }
    }
    if (response.statusCode < 200 || response.statusCode >= 300) {
      String message = 'Request failed (${response.statusCode})';
      final Map<String, String> errors = <String, String>{};
      if (decoded is Map<String, dynamic>) {
        if (decoded['message'] is String) message = decoded['message'] as String;
        final dynamic raw = decoded['errors'];
        if (raw is Map) raw.forEach((key, value) => errors[key.toString()] = value.toString());
      }
      throw ApiException(message, status: response.statusCode, errors: errors);
    }
    return decoded;
  }

  Future<dynamic> _json(String method, String path, Map<String, dynamic> body) async {
    final http.Request request = http.Request(method, _uri(path));
    request.headers['Content-Type'] = 'application/json';
    request.body = jsonEncode(body);
    return _finish(await _send(request));
  }

  /// POST /auth/login. Only used by dev_session.dart to get a test token.
  Future<String> loginForToken(String email, String password) async {
    final dynamic data = await _json('POST', '/auth/login', {'email': email, 'password': password});
    return (data as Map<String, dynamic>)['token'] as String;
  }

  /// POST /media (multipart, field "file"). Returns the url, for example "/uploads/<uuid>.png".
  Future<String> upload(String filePath, String fileName) async {
    final http.MultipartRequest request = http.MultipartRequest('POST', _uri('/media'));
    request.files.add(await http.MultipartFile.fromPath('file', filePath, filename: fileName));
    final dynamic data = _finish(await _send(request));
    return (data as Map<String, dynamic>)['url'] as String;
  }

  /// POST /posts (create). status in the body is DRAFT or ACTIVE.
  Future<Post> createPost(Map<String, dynamic> post) async =>
      Post.fromJson(await _json('POST', '/posts', post) as Map<String, dynamic>);

  /// PUT /posts/{id} (update).
  Future<Post> updatePost(String postId, Map<String, dynamic> post) async =>
      Post.fromJson(await _json('PUT', '/posts/${Uri.encodeComponent(postId)}', post) as Map<String, dynamic>);
}
