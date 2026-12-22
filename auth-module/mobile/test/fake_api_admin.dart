import 'package:bright_ideas/data/api_client.dart';

/// Faux ApiClient pour les tests : enregistre les appels et renvoie des réponses préparées.
/// (Toute classe Dart peut être « implémentée » : aucun vrai réseau n'est utilisé.)
class FakeApi implements ApiClient {
  final List<String> calls = [];
  final Map<String, Object?> getResponses = {};
  final Map<String, Object?> postResponses = {};
  ApiException? postError;
  ApiException? getError;

  @override
  Future<Object?> get(String path) async {
    calls.add('GET $path');
    if (getError != null) throw getError!;
    return getResponses[path];
  }

  @override
  Future<Object?> post(String path, {Map<String, dynamic>? body}) async {
    calls.add('POST $path');
    if (postError != null) throw postError!;
    return postResponses[path];
  }

  // Tolère les méthodes qu'une autre fonctionnalité ajouterait à ApiClient (par exemple clearSession) :
  // sans cela, ce faux ne compilerait plus une fois les branches fusionnées.
  @override
  dynamic noSuchMethod(Invocation invocation) => super.noSuchMethod(invocation);
}
