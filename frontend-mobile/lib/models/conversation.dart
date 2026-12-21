import 'member.dart';

class Conversation {
  final String conversationId;
  final Member other;
  final String lastMessage;
  final String? lastSenderId;
  final DateTime? lastMessageAt;
  final int unreadCount;

  const Conversation({
    required this.conversationId,
    required this.other,
    required this.lastMessage,
    required this.lastSenderId,
    required this.lastMessageAt,
    required this.unreadCount,
  });

  factory Conversation.fromJson(Map<String, dynamic> json) => Conversation(
        conversationId: json['conversationId'] as String,
        other: Member.fromJson(json['other'] as Map<String, dynamic>),
        lastMessage: (json['lastMessage'] as String?) ?? '',
        lastSenderId: json['lastSenderId'] as String?,
        lastMessageAt: json['lastMessageAt'] == null ? null : DateTime.parse(json['lastMessageAt'] as String),
        unreadCount: (json['unreadCount'] as num?)?.toInt() ?? 0,
      );

  Conversation copyWith({String? lastMessage, String? lastSenderId, DateTime? lastMessageAt, int? unreadCount}) => Conversation(
        conversationId: conversationId,
        other: other,
        lastMessage: lastMessage ?? this.lastMessage,
        lastSenderId: lastSenderId ?? this.lastSenderId,
        lastMessageAt: lastMessageAt ?? this.lastMessageAt,
        unreadCount: unreadCount ?? this.unreadCount,
      );
}
