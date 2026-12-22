import 'package:bright_ideas/data/api_client.dart';

/// Faux ApiClient pour les tests : enregistre les appels et renvoie des réponses préparées.
/// (Toute classe Dart peut être « implémentée » : aucun vrai réseau n'est utilisé.)
class FakeApi implements ApiClient {
  final List<String> calls = [];
  final List<Map<String, dynamic>?> bodies = [];
  final Map<String, Object?> getResponses = {};
  final Map<String, Object?> postResponses = {};
  ApiException? postError;
  ApiException? getError;
  int clearSessionCalls = 0;

  @override
  Future<Object?> get(String path) async {
    calls.add('GET $path');
    if (getError != null) throw getError!;
    return getResponses[path];
  }

  @override
  Future<Object?> post(String path, {Map<String, dynamic>? body}) async {
    calls.add('POST $path');
    bodies.add(body);
    if (postError != null) throw postError!;
    return postResponses[path];
  }

  @override
  Future<void> clearSession() async {
    clearSessionCalls++;
  }
}
