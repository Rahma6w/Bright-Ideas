import '../models/message.dart';

/// Adds new messages to the list; a message that is already shown is never added twice.
List<Message> mergeMessages(List<Message> current, List<Message> incoming) {
  final known = current.map((m) => m.messageId).toSet();
  final fresh = incoming.where((m) => !known.contains(m.messageId)).toList();
  return fresh.isEmpty ? current : [...current, ...fresh];
}
