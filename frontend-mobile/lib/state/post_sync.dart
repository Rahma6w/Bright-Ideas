import '../models/post.dart';
import 'feed_controller.dart';
import 'saved_controller.dart';

/// When an idea changes (reaction, save, reply), every list that shows it must show the same numbers.
class PostSync {
  PostSync(this._feed, this._saved);

  final FeedController _feed;
  final SavedController _saved;

  void apply(Post post) {
    _feed.replacePost(post);
    _saved.apply(post);
  }
}
