import '../models/conversation.dart';
import '../models/member.dart';
import '../models/message.dart';
import 'api_client.dart';

class MessagingApi {
  final ApiClient _client;
  MessagingApi(this._client);

  Future<List<Conversation>> inbox() async {
    final list = await _client.get('/conversations') as List;
    return list.map((item) => Conversation.fromJson(item as Map<String, dynamic>)).toList();
  }

  Future<Conversation> open(String userId) async =>
      Conversation.fromJson(await _client.post('/conversations', body: {'userId': userId}) as Map<String, dynamic>);

  /// With no argument: the latest messages. With [since]: what arrived from that moment on (that message included).
  Future<List<Message>> messages(String conversationId, {DateTime? since}) async {
    final list = await _client.get(
      '/conversations/$conversationId/messages',
      query: since == null ? null : {'since': since.toUtc().toIso8601String()},
    ) as List;
    return list.map((item) => Message.fromJson(item as Map<String, dynamic>)).toList();
  }

  Future<Message> send(String conversationId, String body) async =>
      Message.fromJson(await _client.post('/conversations/$conversationId/messages', body: {'body': body}) as Map<String, dynamic>);

  Future<void> markRead(String conversationId) => _client.post('/conversations/$conversationId/read');

  Future<int> unreadCount() async => ((await _client.get('/conversations/unread-count'))['count'] as num).toInt();

  Future<List<Member>> contacts(String search) async {
    final list = await _client.get('/conversations/contacts', query: {'search': search}) as List;
    return list.map((item) => Member.fromJson(item as Map<String, dynamic>)).toList();
  }
}
