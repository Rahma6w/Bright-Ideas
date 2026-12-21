import 'dart:async';
import 'dart:convert';

import 'package:http/http.dart' as http;

import '../config/api_config.dart';
import 'token_store.dart';

/// The API always answers errors as { "message": "...", "errors": { "field": "..." } }.
class ApiException implements Exception {
  final String message;
  final int? status;
  final Map<String, String> fieldErrors;

  const ApiException(this.message, {this.status, this.fieldErrors = const {}});

  @override
  String toString() => message;
}

/// The only door between the app and the Spring Boot API (like src/api.js on the web).
class ApiClient {
  final http.Client _http;
  final TokenStore tokenStore;

  /// Called when the server no longer accepts the stored token (expired, or the password changed).
  void Function()? onUnauthorized;

  ApiClient({required this.tokenStore, http.Client? client}) : _http = client ?? http.Client();

  static const _timeout = Duration(seconds: 15);

  Future<dynamic> get(String path, {Map<String, String>? query}) => _send('GET', path, query: query);
  Future<dynamic> post(String path, {Object? body}) => _send('POST', path, body: body);
  Future<dynamic> put(String path, {Object? body}) => _send('PUT', path, body: body);

  Future<dynamic> _send(String method, String path, {Map<String, String>? query, Object? body}) async {
    final token = await tokenStore.read();
    final uri = Uri.parse('${ApiConfig.baseUrl}$path').replace(queryParameters: (query == null || query.isEmpty) ? null : query);
    final headers = <String, String>{
      'Accept': 'application/json',
      if (token != null) 'Authorization': 'Bearer $token',
      if (body != null) 'Content-Type': 'application/json',
    };

    http.Response response;
    try {
      final request = http.Request(method, uri)..headers.addAll(headers);
      if (body != null) request.body = jsonEncode(body);
      response = await http.Response.fromStream(await _http.send(request).timeout(_timeout));
    } on TimeoutException {
      throw const ApiException('The server took too long to answer. Please try again.');
    } on http.ClientException {
      throw const ApiException('We can’t reach the server. Please check that the backend is running.');
    }

    if (response.statusCode == 401 && token != null && await tokenStore.read() == token) {
      await tokenStore.save(null);
      onUnauthorized?.call();
    }

    if (response.statusCode < 200 || response.statusCode >= 300) {
      var message = 'Request failed (${response.statusCode})';
      var fieldErrors = <String, String>{};
      try {
        final decoded = jsonDecode(utf8.decode(response.bodyBytes));
        if (decoded is Map<String, dynamic>) {
          message = (decoded['message'] as String?) ?? message;
          final errors = decoded['errors'];
          if (errors is Map) fieldErrors = errors.map((key, value) => MapEntry(key.toString(), value.toString()));
        }
      } catch (_) {
        // The response had no JSON body.
      }
      throw ApiException(message, status: response.statusCode, fieldErrors: fieldErrors);
    }
    if (response.statusCode == 204 || response.bodyBytes.isEmpty) return null;
    return jsonDecode(utf8.decode(response.bodyBytes));
  }
}
