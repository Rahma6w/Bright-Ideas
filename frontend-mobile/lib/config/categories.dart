// Bright Ideas — Configuration mobile (categories) (thème, URL d'API, traductions).
/// A filter or sort option. The ids are the values the Spring Boot API expects.
class Choice {
  const Choice(this.id, this.label);
  final String id;
  final String label;
}

/// Values match the backend enum com.brightideas.entity.Category (and frontend-web/src/config/categories.js).
const List<Choice> categories = [
  Choice('TECH', 'Tech'),
  Choice('COMMUNITY', 'Community'),
  Choice('EDUCATION', 'Education'),
  Choice('ENVIRONMENT', 'Environment'),
  Choice('HEALTH', 'Health'),
  Choice('ART_CULTURE', 'Art & culture'),
  Choice('BUSINESS', 'Business'),
  Choice('OTHER', 'Other'),
];

/// "All" is a filter only; it is never sent to the API as a category.
const String allCategories = 'ALL';
const List<Choice> categoryFilters = [Choice(allCategories, 'All'), ...categories];

// Méthode categoryLabel : traite cette action ou construit l'interface.
String categoryLabel(String id) {
  for (final category in categories) {
    if (category.id == id) return category.label;
  }
  return id;
}

/// Match the backend enums FeedSort and TimeRange. Ranking happens on the server.
const List<Choice> sortOptions = [Choice('HOT', 'Hot'), Choice('NEW', 'New'), Choice('TOP', 'Top')];
const List<Choice> timeRanges = [
  Choice('TODAY', 'Today'),
  Choice('WEEK', 'This week'),
  Choice('MONTH', 'This month'),
  Choice('ALL', 'All time'),
];
