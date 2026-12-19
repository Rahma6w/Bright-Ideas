/// A choice shown in a dropdown: the value the API expects + the text we show.
class Option {
  const Option(this.id, this.label);
  final String id;
  final String label;
}

/// Same values as the Java enum com.brightideas.entity.Category.
const List<Option> categories = [
  Option('TECH', 'Tech'),
  Option('COMMUNITY', 'Community'),
  Option('EDUCATION', 'Education'),
  Option('ENVIRONMENT', 'Environment'),
  Option('HEALTH', 'Health'),
  Option('ART_CULTURE', 'Art & culture'),
  Option('BUSINESS', 'Business'),
  Option('OTHER', 'Other'),
];

/// Files accepted by POST /api/media.
final RegExp filePattern = RegExp(r'\.(png|jpe?g|gif|webp|pdf|docx?|pptx?)$', caseSensitive: false);
const int maxFileSize = 20 * 1024 * 1024;
