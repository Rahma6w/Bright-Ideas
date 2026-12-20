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

  Future<UserProfile> getProfile() async {
    final response = await http.get(Uri.parse('$baseUrl/profile/1'));
    if (response.statusCode != 200) {
      throw Exception('Profile unavailable');
    }
    return UserProfile.fromJson(
      jsonDecode(response.body) as Map<String, dynamic>,
    );
  }

  Future<List<ProjectItem>> getProjects() async {
    final response = await http.get(Uri.parse('$baseUrl/profile/1/projects'));
    if (response.statusCode != 200) {
      throw Exception('Projects unavailable');
    }
    final data = jsonDecode(response.body) as List<dynamic>;
    return data
        .map((item) => ProjectItem.fromJson(item as Map<String, dynamic>))
        .toList();
  }

  Future<List<PostItem>> getPosts() async {
    final response = await http.get(Uri.parse('$baseUrl/profile/1/posts'));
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
}
