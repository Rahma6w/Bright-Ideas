import 'package:bright_ideas_mobile/utils.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  test('file rule matches the back end', () {
    expect(filePattern.hasMatch('plan.pdf'), true);
    expect(filePattern.hasMatch('photo.JPG'), true);
    expect(filePattern.hasMatch('movie.mp4'), false);
  });
}
