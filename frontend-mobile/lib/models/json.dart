// Bright Ideas — Modèle Dart (json) reflétant les objets JSON de l'API.
/// The API sends dates as ISO-8601 text, for example "2026-12-17T08:30:00Z".
DateTime parseDate(Object? value) {
  if (value is String) {
    final parsed = DateTime.tryParse(value);
    if (parsed != null) return parsed.toLocal();
  }
  return DateTime.now();
}

List<String> stringList(Object? value) =>
    value is List ? value.map((item) => item.toString()).toList() : const <String>[];
