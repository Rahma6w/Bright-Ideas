import 'dart:convert';

import 'package:http/http.dart' as http;

import '../models/badge_progress.dart';
import 'api_service.dart';

class BadgeApiService {
  const BadgeApiService({required this.accessToken});

  final String? accessToken;

  Future<List<BadgeProgress>> getMyBadges() async {
    final token = accessToken?.trim();
    if (token == null || token.isEmpty) {
      throw StateError('Sign in to load your badge progress.');
    }

    final response = await http.get(
      Uri.parse('${ApiService.baseUrl}/users/me/badges'),
      headers: {'Authorization': 'Bearer $token'},
    );
    if (response.statusCode != 200) {
      throw Exception('Badge progress unavailable (${response.statusCode}).');
    }

    final data = jsonDecode(response.body) as List<dynamic>;
    return data
        .map((item) => BadgeProgress.fromJson(item as Map<String, dynamic>))
        .toList();
  }
}
