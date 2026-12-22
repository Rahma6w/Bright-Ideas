import 'package:cookie_jar/cookie_jar.dart';
import 'package:dio/dio.dart';
import 'package:dio_cookie_manager/dio_cookie_manager.dart';
import 'package:path_provider/path_provider.dart';

import '../core/config.dart';

/// Erreur de communication avec le backend, avec un message prêt à afficher.
class ApiException implements Exception {
  const ApiException(this.message, {this.statusCode, this.fieldErrors = const {}});

  final String message;
  final int? statusCode;

  /// Erreurs par champ envoyées par le backend, par exemple {"email": "..."}.
  final Map<String, String> fieldErrors;

  @override
  String toString() => message;
}

/// Envoie les requêtes HTTP au backend Spring Boot.
///
/// Le backend identifie l'utilisateur grâce à un cookie de session : un "cookie jar"
/// l'enregistre sur le téléphone et le renvoie à chaque requête (comme un navigateur).
/// Chaque POST demande d'abord un token CSRF, exigé par Spring Security.
class ApiClient {
  ApiClient._(this._dio, this._cookieJar);

  final Dio _dio;
  final CookieJar _cookieJar;

  static Future<ApiClient> create() async {
    final directory = await getApplicationDocumentsDirectory();
    final cookieJar = PersistCookieJar(
      ignoreExpires: true,
      storage: FileStorage('${directory.path}/.cookies/'),
    );
    final dio = Dio(
      BaseOptions(
        baseUrl: AppConfig.apiUrl,
        connectTimeout: const Duration(seconds: 10),
        receiveTimeout: const Duration(seconds: 15),
        headers: {'Accept': 'application/json'},
      ),
    );
    dio.interceptors.add(CookieManager(cookieJar));
    return ApiClient._(dio, cookieJar);
  }

  /// Oublie le cookie de session enregistré sur le téléphone (après la suppression du compte).
  Future<void> clearSession() => _cookieJar.deleteAll();

  Future<Object?> get(String path) {
    return _send(() => _dio.get<Object?>(path));
  }

  Future<Object?> post(String path, {Map<String, dynamic>? body}) {
    return _send(() async {
      final csrf = (await _dio.get<Map<String, dynamic>>('/api/auth/csrf')).data!;
      return _dio.post<Object?>(
        path,
        data: body,
        options: Options(
          headers: {csrf['headerName'] as String: csrf['token'] as String},
        ),
      );
    });
  }

  Future<Object?> _send(Future<Response<Object?>> Function() request) async {
    try {
      return (await request()).data;
    } on DioException catch (error) {
      throw _toApiException(error);
    }
  }

  ApiException _toApiException(DioException error) {
    final response = error.response;
    if (response == null) {
      return ApiException(
        "We can't reach the server at ${AppConfig.apiUrl}. "
        'Check that the backend is running and try again.',
      );
    }
    var message = 'Something went wrong. Please try again.';
    var fieldErrors = <String, String>{};
    final data = response.data;
    if (data is Map) {
      message = data['message'] as String? ?? message;
      final raw = data['fieldErrors'];
      if (raw is Map) {
        fieldErrors = raw.map((key, value) => MapEntry(key.toString(), value.toString()));
      }
    }
    return ApiException(message, statusCode: response.statusCode, fieldErrors: fieldErrors);
  }
}
