import 'dart:convert';

import 'package:flutter/foundation.dart';
import 'package:http/http.dart' as http;

import '../models/workshop_models.dart';

class ApiService {
  static String get baseUrl {
    const configured = String.fromEnvironment('API_BASE_URL');
    if (configured.isNotEmpty) return configured;
    if (kIsWeb) return 'http://localhost:8080/api';
    return 'http://10.0.2.2:8080/api';
  }

  Future<UserProfile> getProfile({String? userId}) async {
    final path = userId == null
        ? '/profile/1'
        : '/users/${Uri.encodeComponent(userId)}';
    final response = await http.get(Uri.parse('$baseUrl$path'));
    if (response.statusCode != 200) {
      throw Exception('Profile unavailable');
    }
    return UserProfile.fromJson(
      jsonDecode(response.body) as Map<String, dynamic>,
    );
  }

  Future<List<ProjectItem>> getProjects({String? userId}) async {
    final path = userId == null
        ? '/profile/1/projects'
        : '/users/${Uri.encodeComponent(userId)}/projects';
    final response = await http.get(Uri.parse('$baseUrl$path'));
    if (response.statusCode != 200) {
      throw Exception('Projects unavailable');
    }
    final data = jsonDecode(response.body) as List<dynamic>;
    return data
        .map((item) => ProjectItem.fromJson(item as Map<String, dynamic>))
        .toList();
  }

  Future<List<PostItem>> getPosts({String? userId}) async {
    final path = userId == null
        ? '/profile/1/posts'
        : '/users/${Uri.encodeComponent(userId)}/posts';
    final response = await http.get(Uri.parse('$baseUrl$path'));
    if (response.statusCode != 200) {
      throw Exception('Posts unavailable');
    }
    final data = jsonDecode(response.body) as List<dynamic>;
    return data
        .map((item) => PostItem.fromJson(item as Map<String, dynamic>))
        .toList();
  }

  Future<UserProfile> updateProfile(
    int id,
    String name,
    String bio,
    String location,
  ) async {
    final response = await http.put(
      Uri.parse('$baseUrl/profile/$id'),
      headers: {'Content-Type': 'application/json'},
      body: jsonEncode({'name': name, 'bio': bio, 'location': location}),
    );
    if (response.statusCode != 200) {
      throw Exception('Update failed');
    }
    return UserProfile.fromJson(
      jsonDecode(response.body) as Map<String, dynamic>,
    );
  }

  Future<void> updateMyProfile({
    required String accessToken,
    required String name,
    required String bio,
    required String location,
  }) async {
    final response = await http.put(
      Uri.parse('$baseUrl/users/me'),
      headers: _authorizedHeaders(accessToken),
      body: jsonEncode({'name': name, 'bio': bio, 'location': location}),
    );
    if (response.statusCode != 200) {
      throw Exception(_errorMessage(response, 'Profile update failed.'));
    }
  }

  Future<void> reportPost({
    required String postId,
    required String accessToken,
    required String reason,
    String? details,
  }) {
    return _submitReport(
      '/posts/${Uri.encodeComponent(postId)}/reports',
      accessToken: accessToken,
      reason: reason,
      details: details,
    );
  }

  Future<void> reportProfile({
    required String userId,
    required String accessToken,
    required String reason,
    String? details,
  }) {
    return _submitReport(
      '/users/${Uri.encodeComponent(userId)}/reports',
      accessToken: accessToken,
      reason: reason,
      details: details,
    );
  }

  Future<void> _submitReport(
    String path, {
    required String accessToken,
    required String reason,
    String? details,
  }) async {
    final token = accessToken.trim();
    if (token.isEmpty) throw StateError('Sign in before sending a report.');
    final response = await http.post(
      Uri.parse('$baseUrl$path'),
      headers: _authorizedHeaders(token),
      body: jsonEncode({
        'reason': reason,
        'details': details?.trim().isEmpty == true ? null : details?.trim(),
      }),
    );
    if (response.statusCode != 201) {
      throw Exception(_errorMessage(response, 'The report could not be sent.'));
    }
  }

  Map<String, String> _authorizedHeaders(String accessToken) => {
    'Authorization': 'Bearer $accessToken',
    'Content-Type': 'application/json',
  };

  String _errorMessage(http.Response response, String fallback) {
    try {
      final body = jsonDecode(response.body) as Map<String, dynamic>;
      return body['message'] as String? ?? fallback;
    } on FormatException {
      return fallback;
    } on TypeError {
      return fallback;
    }
  }
}
