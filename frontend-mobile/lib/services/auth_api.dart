import '../models/member.dart';
import 'api_client.dart';

/// Answer of /auth/register and /auth/login.
class AuthResult {
  final String token;
  final Member user;
  const AuthResult(this.token, this.user);
}

class AuthApi {
  final ApiClient _client;
  AuthApi(this._client);

  AuthResult _result(dynamic json) =>
      AuthResult(json['token'] as String, Member.fromJson(json['user'] as Map<String, dynamic>));

  Future<AuthResult> register({required String name, required String username, required String email, required String password}) async =>
      _result(await _client.post('/auth/register', body: {'name': name.trim(), 'username': username, 'email': email.trim(), 'password': password}));

  Future<AuthResult> login({required String email, required String password}) async =>
      _result(await _client.post('/auth/login', body: {'email': email.trim(), 'password': password}));

  Future<Member> me() async => Member.fromJson(await _client.get('/auth/me') as Map<String, dynamic>);
}
