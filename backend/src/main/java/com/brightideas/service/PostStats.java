package com.brightideas.service;

/* Bright Ideas — Service métier (PostStats) implémentant les règles applicatives et validations. */
import com.brightideas.entity.Comment;
import com.brightideas.entity.Reaction;
import com.brightideas.entity.ReactionType;
import com.brightideas.repository.CommentRepository;
import com.brightideas.repository.ReactionRepository;
import org.springframework.stereotype.Component;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Fire, Ice and reply totals for a group of ideas. */
@Component
/** Définition de class PostStats. */
public class PostStats {
    private final ReactionRepository reactionRepository;
    private final CommentRepository commentRepository;
    public PostStats(ReactionRepository reactionRepository, CommentRepository commentRepository) { this.reactionRepository = reactionRepository; this.commentRepository = commentRepository; }

    /** Définition de record Stats. */
    public record Stats(long fire, long ice, long replies, ReactionType viewerReaction) {
        static final Stats NONE = new Stats(0, 0, 0, null);
    }

    /** Méthode of : exécute cette opération métier. */
    public Map<String, Stats> of(Collection<String> postIds, String viewerId) {
        if (postIds.isEmpty()) return Map.of();
        Map<String, List<Reaction>> reactions = reactionRepository.findByPostIdIn(postIds).stream().collect(Collectors.groupingBy(Reaction::getPostId));
        Map<String, Long> replies = commentRepository.findReplyRefsByPostIds(postIds).stream().collect(Collectors.groupingBy(Comment::getPostId, Collectors.counting()));
        return postIds.stream().distinct().collect(Collectors.toMap(Function.identity(), postId -> {
            List<Reaction> list = reactions.getOrDefault(postId, List.of());
            long fire = list.stream().filter(r -> r.getType() == ReactionType.FIRE).count();
            ReactionType mine = list.stream().filter(r -> r.getUserId().equals(viewerId)).map(Reaction::getType).findFirst().orElse(null);
            return new Stats(fire, list.size() - fire, replies.getOrDefault(postId, 0L), mine);
        }));
    }
}
