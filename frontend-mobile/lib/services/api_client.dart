// Bright Ideas — Service réseau Flutter (api_client) communiquant avec l'API REST.
import 'dart:async';
import 'dart:convert';

import 'package:http/http.dart' as http;
import 'package:image_picker/image_picker.dart';
import 'token_store.dart';

/// Every failed call ends up as one of these. [errors] maps a field name to its message (like the web app).
class ApiException implements Exception {
  ApiException(this.message, {this.statusCode, this.errors = const {}});

  final String message;

  /// null when the server could not be reached at all.
  final int? statusCode;
  final Map<String, String> errors;

  bool get isUnreachable => statusCode == null;

  @override
  String toString() => message;
}

/// The only place that talks HTTP to the Spring Boot API: adds the JWT, decodes JSON, turns errors into [ApiException].
class ApiClient {
  ApiClient({required this.baseUrl, required this.tokens, http.Client? client}) : _client = client ?? http.Client();

  final String baseUrl;
  final TokenStore tokens;
  final http.Client _client;

  /// Called when the server no longer accepts the stored token (expired, or the password changed).
  void Function()? onUnauthorized;

  Future<dynamic> get(String path, {Map<String, String>? query}) => _send('GET', path, query: query);
  Future<dynamic> post(String path, {Object? body}) => _send('POST', path, body: body);
  Future<dynamic> put(String path, {Object? body}) => _send('PUT', path, body: body);
  Future<dynamic> patch(String path, {Object? body}) => _send('PATCH', path, body: body);
  Future<dynamic> delete(String path) => _send('DELETE', path);

  /// Uploads one file (a picture or a video from the phone) to /media and returns {"url": "/uploads/..."}.
  Future<dynamic> upload(String path, XFile file) async {
    final token = await tokens.read();
    final request = http.MultipartRequest('POST', Uri.parse('$baseUrl$path'));
    request.headers['Accept'] = 'application/json';
    if (token != null) request.headers['Authorization'] = 'Bearer $token';
     request.files.add(http.MultipartFile.fromBytes('file', await file.readAsBytes(), filename: file.name));
    final http.Response response;
    try {
      final streamed = await _client.send(request).timeout(const Duration(minutes: 3));
      response = await http.Response.fromStream(streamed);
    } catch (_) {
      throw ApiException('We can’t reach the server. Please check that the backend is running.');
    }
    if (response.statusCode < 200 || response.statusCode >= 300) throw _errorFrom(response);
    return jsonDecode(utf8.decode(response.bodyBytes));
  }

  /// A Server-Sent Events connection: every text line the server pushes. Used for real-time messages.
  Stream<String> lines(String path) async* {
    final token = await tokens.read();
    final request = http.Request('GET', Uri.parse('$baseUrl$path'));
    request.headers['Accept'] = 'text/event-stream';
    if (token != null) request.headers['Authorization'] = 'Bearer $token';
    final response = await _client.send(request);
    if (response.statusCode != 200) throw ApiException('Live messages are not available.', statusCode: response.statusCode);
    yield* response.stream.transform(utf8.decoder).transform(const LineSplitter());
  }

  // Méthode _send : traite cette action ou construit l'interface.
  Future<dynamic> _send(String method, String path, {Map<String, String>? query, Object? body}) async {
    final token = await tokens.read();
    final uri = Uri.parse('$baseUrl$path').replace(queryParameters: query);

    final request = http.Request(method, uri);
    request.headers['Accept'] = 'application/json';
    if (token != null) request.headers['Authorization'] = 'Bearer $token';
    if (body != null) {
      request.headers['Content-Type'] = 'application/json';
      request.body = jsonEncode(body);
    }

    final http.Response response;
    try {
      final streamed = await _client.send(request).timeout(const Duration(seconds: 15));
      response = await http.Response.fromStream(streamed);
    } catch (_) {
      throw ApiException('We can’t reach the server. Please check that the backend is running.');
    }

    if (response.statusCode == 401 && token != null) {
      // Expired token, or the password was changed: forget it.
      if (await tokens.read() == token) {
        await tokens.clear();
        onUnauthorized?.call();
      }
      // Reading public content still works as a guest.
      if (method == 'GET') return _send(method, path, query: query);
    }

    if (response.statusCode < 200 || response.statusCode >= 300) throw _errorFrom(response);
    if (response.statusCode == 204 || response.bodyBytes.isEmpty) return null;
    return jsonDecode(utf8.decode(response.bodyBytes));
  }

  /// Every error body from the backend looks like {"message": "...", "errors": {"field": "..."}}.
  ApiException _errorFrom(http.Response response) {
    var message = 'Request failed (${response.statusCode})';
    var errors = <String, String>{};
    try {
      final body = jsonDecode(utf8.decode(response.bodyBytes));
      if (body is Map) {
        final text = body['message'];
        if (text is String && text.isNotEmpty) message = text;
        final fields = body['errors'];
        if (fields is Map) {
          errors = fields.map((key, value) => MapEntry('$key', '$value'));
        }
      }
    } catch (_) {
      // The response had no JSON body.
    }
    return ApiException(message, statusCode: response.statusCode, errors: errors);
  }
}
