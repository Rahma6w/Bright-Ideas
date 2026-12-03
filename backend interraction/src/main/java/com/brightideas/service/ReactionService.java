package com.brightideas.service;

import com.brightideas.dto.IdeaResponse;
import com.brightideas.entity.Idea;
import com.brightideas.entity.Reaction;
import com.brightideas.entity.ReactionType;
import com.brightideas.repository.IdeaRepository;
import com.brightideas.repository.ReactionRepository;
import com.brightideas.repository.UserRepository;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** Fire / Ice reactions: at most one active reaction per user and idea. */
@Service
public class ReactionService {

    private static final long REPUTATION_PER_REACTION = 1;

    private final IdeaService ideaService;
    private final IdeaRepository ideaRepository;
    private final ReactionRepository reactionRepository;
    private final UserRepository userRepository;
    private final BadgeService badgeService;

    public ReactionService(
            IdeaService ideaService,
            IdeaRepository ideaRepository,
            ReactionRepository reactionRepository,
            UserRepository userRepository,
            BadgeService badgeService) {
        this.ideaService = ideaService;
        this.ideaRepository = ideaRepository;
        this.reactionRepository = reactionRepository;
        this.userRepository = userRepository;
        this.badgeService = badgeService;
    }

    /** Sets the reaction (a new one, or switches Fire <-> Ice). Repeating the same call changes nothing. */
    public IdeaResponse react(String userId, String ideaId, ReactionType type) {
        Idea idea = ideaService.findOrThrow(ideaId);
        Optional<Reaction> existing = reactionRepository.findByIdeaIdAndUserId(ideaId, userId);

        if (existing.isEmpty()) {
            Reaction reaction = new Reaction();
            reaction.setIdeaId(ideaId);
            reaction.setUserId(userId);
            reaction.setType(type);
            reactionRepository.save(reaction);
            ideaRepository.incrementCounters(ideaId, delta(type, ReactionType.FIRE), delta(type, ReactionType.ICE), 0);
            rewardAuthor(idea, userId, REPUTATION_PER_REACTION);
        } else if (existing.get().getType() != type) {
            Reaction reaction = existing.get();
            ReactionType previous = reaction.getType();
            reaction.setType(type);
            reactionRepository.save(reaction);
            ideaRepository.incrementCounters(
                    ideaId,
                    delta(type, ReactionType.FIRE) - delta(previous, ReactionType.FIRE),
                    delta(type, ReactionType.ICE) - delta(previous, ReactionType.ICE),
                    0);
        }
        return ideaService.getById(ideaId, userId);
    }

    /** Removes the user's reaction. Nothing happens when there is none. */
    public IdeaResponse removeReaction(String userId, String ideaId) {
        Idea idea = ideaService.findOrThrow(ideaId);
        reactionRepository.findByIdeaIdAndUserId(ideaId, userId).ifPresent(reaction -> {
            reactionRepository.delete(reaction);
            ideaRepository.incrementCounters(
                    ideaId, -delta(reaction.getType(), ReactionType.FIRE), -delta(reaction.getType(), ReactionType.ICE), 0);
            rewardAuthor(idea, userId, -REPUTATION_PER_REACTION);
        });
        return ideaService.getById(ideaId, userId);
    }

    private static long delta(ReactionType actual, ReactionType counted) {
        return actual == counted ? 1 : 0;
    }

    /** Reputation goes to the author; reacting to your own idea earns nothing. */
    private void rewardAuthor(Idea idea, String reactingUserId, long reputationDelta) {
        if (idea.getAuthorId().equals(reactingUserId)) {
            return;
        }
        userRepository.addReputation(idea.getAuthorId(), reputationDelta);
        if (reputationDelta > 0) {
            badgeService.evaluate(idea.getAuthorId());
        }
    }
}
