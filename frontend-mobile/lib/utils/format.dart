// Bright Ideas — Utilitaire Dart (format) pour le formatage et les validations.
/// "just now", "5m ago", "2h ago", "3d ago", "2w ago", "4mo ago", "1y ago" (same as the web app).
String formatRelativeTime(DateTime date, {DateTime? now}) {
  final minutes = (now ?? DateTime.now()).difference(date).inMinutes;
  if (minutes < 1) return 'just now';
  if (minutes < 60) return '${minutes}m ago';

  final hours = minutes ~/ 60;
  if (hours < 24) return '${hours}h ago';

  final days = hours ~/ 24;
  if (days < 7) return '${days}d ago';
  if (days < 30) return '${days ~/ 7}w ago';
  if (days < 365) return '${days ~/ 30}mo ago';
  return '${days ~/ 365}y ago';
}

String pluralise(int count, String singular, [String? plural]) =>
    '$count ${count == 1 ? singular : (plural ?? '${singular}s')}';

// Méthode initialsOf : traite cette action ou construit l'interface.
String initialsOf(String name) {
  final parts = name.trim().split(RegExp(r'\s+')).where((part) => part.isNotEmpty).toList();
  if (parts.isEmpty) return '?';
  if (parts.length == 1) return parts.first.substring(0, 1).toUpperCase();
  return (parts.first.substring(0, 1) + parts.last.substring(0, 1)).toUpperCase();
}
