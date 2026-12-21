class Message {
  final String messageId;
  final String conversationId;
  final String senderId;
  final String body;
  final DateTime createdAt;

  const Message({
    required this.messageId,
    required this.conversationId,
    required this.senderId,
    required this.body,
    required this.createdAt,
  });

  factory Message.fromJson(Map<String, dynamic> json) => Message(
        messageId: json['messageId'] as String,
        conversationId: json['conversationId'] as String,
        senderId: json['senderId'] as String,
        body: json['body'] as String,
        createdAt: DateTime.parse(json['createdAt'] as String),
      );
}
