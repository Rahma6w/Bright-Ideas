package com.brightideas.service;

import com.brightideas.entity.Badge;
import com.brightideas.entity.TransactionType;
import com.brightideas.entity.User;
import com.brightideas.repository.CommentRepository;
import com.brightideas.repository.CreditTransactionRepository;
import com.brightideas.repository.IdeaRepository;
import com.brightideas.repository.UserRepository;
import org.springframework.stereotype.Service;

/**
 * Awards badges. evaluate() is cheap and idempotent: call it after anything that can unlock a badge
 * (new idea, reply, reaction received, spark sent). Badges are never taken away.
 */
@Service
public class BadgeService {

    private static final long IDEA_MAKER_IDEAS = 5;
    private static final long CONVERSATIONALIST_REPLIES = 10;
    private static final long CROWD_FAVOURITE_ENGAGEMENT = 100;
    private static final long RISING_STAR_REPUTATION = 1000;

    private final UserRepository userRepository;
    private final IdeaRepository ideaRepository;
    private final CommentRepository commentRepository;
    private final CreditTransactionRepository transactionRepository;

    public BadgeService(
            UserRepository userRepository,
            IdeaRepository ideaRepository,
            CommentRepository commentRepository,
            CreditTransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.ideaRepository = ideaRepository;
        this.commentRepository = commentRepository;
        this.transactionRepository = transactionRepository;
    }

    public void evaluate(String userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return;
        }
        long ideas = ideaRepository.countByAuthorId(userId);
        award(user, Badge.FIRST_IDEA, ideas >= 1);
        award(user, Badge.IDEA_MAKER, ideas >= IDEA_MAKER_IDEAS);
        award(user, Badge.CONVERSATIONALIST, commentRepository.countByAuthorId(userId) >= CONVERSATIONALIST_REPLIES);
        award(user, Badge.CROWD_FAVOURITE,
                ideaRepository.existsByAuthorIdAndEngagementGreaterThanEqual(userId, CROWD_FAVOURITE_ENGAGEMENT));
        award(user, Badge.GENEROUS, transactionRepository.existsByUserIdAndType(userId, TransactionType.SPARK_SENT));
        award(user, Badge.RISING_STAR, user.getReputation() >= RISING_STAR_REPUTATION);
    }

    private void award(User user, Badge badge, boolean earned) {
        if (earned && !user.getBadges().contains(badge)) {
            userRepository.addBadge(user.getId(), badge);
        }
    }
}
