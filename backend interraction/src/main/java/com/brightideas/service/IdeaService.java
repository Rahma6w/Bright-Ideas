package com.brightideas.service;

import com.brightideas.dto.CreateIdeaRequest;
import com.brightideas.dto.FeedResponse;
import com.brightideas.dto.IdeaResponse;
import com.brightideas.dto.UserResponse;
import com.brightideas.entity.Category;
import com.brightideas.entity.Idea;
import com.brightideas.entity.Media;
import com.brightideas.entity.Reaction;
import com.brightideas.entity.ReactionType;
import com.brightideas.entity.SavedIdea;
import com.brightideas.entity.User;
import com.brightideas.exception.NotFoundException;
import com.brightideas.mapper.IdeaMapper;
import com.brightideas.mapper.UserMapper;
import com.brightideas.repository.IdeaFilter;
import com.brightideas.repository.IdeaRepository;
import com.brightideas.repository.ReactionRepository;
import com.brightideas.repository.SavedIdeaRepository;
import com.brightideas.repository.UserRepository;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class IdeaService {

    private static final int MAX_PAGE_SIZE = 50;
    private static final int MAX_IDS = 100;
    private static final int MAX_SEARCH_LENGTH = 100;
    private static final long REPUTATION_FOR_NEW_IDEA = 5;

    private final IdeaRepository ideaRepository;
    private final UserRepository userRepository;
    private final ReactionRepository reactionRepository;
    private final SavedIdeaRepository savedIdeaRepository;
    private final BadgeService badgeService;

    public IdeaService(
            IdeaRepository ideaRepository,
            UserRepository userRepository,
            ReactionRepository reactionRepository,
            SavedIdeaRepository savedIdeaRepository,
            BadgeService badgeService) {
        this.ideaRepository = ideaRepository;
        this.userRepository = userRepository;
        this.reactionRepository = reactionRepository;
        this.savedIdeaRepository = savedIdeaRepository;
        this.badgeService = badgeService;
    }

    /**
     * One page of the feed. "new" and "top" are sorted and paginated by MongoDB. "hot" depends on the current
     * time, so the matching ideas are loaded and ranked in memory (fine for thousands of ideas; precompute a
     * score if the catalogue grows much larger).
     *
     * @param category null means every category
     * @param viewerId null for anonymous visitors
     */
    public FeedResponse feed(
            FeedSort sort, TimeRange range, Category category, String search, int offset, int limit, String viewerId) {
        int safeOffset = Math.max(0, offset);
        int safeLimit = Math.min(Math.max(1, limit), MAX_PAGE_SIZE);
        Instant now = Instant.now();
        String safeSearch = search == null ? "" : search.substring(0, Math.min(search.length(), MAX_SEARCH_LENGTH));
        IdeaFilter filter = new IdeaFilter(category, range.since(now), FeedRanking.searchWords(safeSearch));

        long total;
        List<Idea> page;
        if (sort == FeedSort.HOT) {
            List<Idea> ranked = FeedRanking.sortHot(ideaRepository.findMatching(filter), Idea::getCreatedAt, Idea::getEngagement, now);
            total = ranked.size();
            page = ranked.subList(Math.min(safeOffset, ranked.size()), Math.min(safeOffset + safeLimit, ranked.size()));
        } else {
            Sort order = sort == FeedSort.NEW
                    ? Sort.by(Sort.Direction.DESC, "createdAt")
                    : Sort.by(Sort.Direction.DESC, "engagement").and(Sort.by(Sort.Direction.DESC, "createdAt"));
            total = ideaRepository.countMatching(filter);
            page = ideaRepository.findPage(filter, order, safeOffset, safeLimit);
        }
        return new FeedResponse(toResponses(page, viewerId), total, safeOffset + page.size() < total);
    }

    /** Ideas in the same order as the ids given. Unknown ids are skipped. */
    public List<IdeaResponse> getByIds(List<String> ids, String viewerId) {
        List<String> limited = ids.stream().distinct().limit(MAX_IDS).toList();
        Map<String, Idea> found = ideaRepository.findAllById(limited).stream()
                .collect(Collectors.toMap(Idea::getId, Function.identity()));
        List<Idea> ordered = limited.stream().map(found::get).filter(java.util.Objects::nonNull).toList();
        return toResponses(ordered, viewerId);
    }

    public IdeaResponse getById(String ideaId, String viewerId) {
        return toResponse(findOrThrow(ideaId), viewerId);
    }

    public IdeaResponse create(String authorId, CreateIdeaRequest request) {
        User author = userRepository.findById(authorId).orElseThrow(() -> new NotFoundException("User not found."));

        Idea idea = new Idea();
        idea.setAuthorId(author.getId());
        idea.setAuthorName(author.getName());
        idea.setCategory(request.category());
        idea.setTitle(request.title().trim());
        idea.setDescription(request.description().trim());
        if (request.media() != null) {
            idea.setMedia(new Media(
                    request.media().type(), request.media().src(), request.media().poster(), request.media().alt()));
        }
        idea.setSearchText(FeedRanking.buildSearchText(
                idea.getTitle(), idea.getDescription(), author.getName(), request.category().label()));
        Idea saved = ideaRepository.save(idea);

        userRepository.addReputation(authorId, REPUTATION_FOR_NEW_IDEA);
        badgeService.evaluate(authorId);
        return toResponse(saved, authorId);
    }

    public Idea findOrThrow(String ideaId) {
        return ideaRepository.findById(ideaId).orElseThrow(() -> new NotFoundException("Idea not found."));
    }

    public IdeaResponse toResponse(Idea idea, String viewerId) {
        return toResponses(List.of(idea), viewerId).get(0);
    }

    /** Adds the authors and, for a signed-in viewer, their reaction and saved flag (3 queries for a whole page). */
    public List<IdeaResponse> toResponses(List<Idea> ideas, String viewerId) {
        if (ideas.isEmpty()) {
            return List.of();
        }
        Set<String> authorIds = ideas.stream().map(Idea::getAuthorId).collect(Collectors.toSet());
        Map<String, UserResponse> authors = userRepository.findAllById(authorIds).stream()
                .collect(Collectors.toMap(User::getId, UserMapper::toResponse));

        List<String> ideaIds = ideas.stream().map(Idea::getId).toList();
        Map<String, ReactionType> reactions = viewerId == null
                ? Map.of()
                : reactionRepository.findByUserIdAndIdeaIdIn(viewerId, ideaIds).stream()
                        .collect(Collectors.toMap(Reaction::getIdeaId, Reaction::getType));
        Set<String> saved = viewerId == null
                ? Set.of()
                : savedIdeaRepository.findByUserIdAndIdeaIdIn(viewerId, ideaIds).stream()
                        .map(SavedIdea::getIdeaId)
                        .collect(Collectors.toSet());

        return ideas.stream()
                .map(idea -> IdeaMapper.toResponse(
                        idea, authors.get(idea.getAuthorId()), reactions.get(idea.getId()), saved.contains(idea.getId())))
                .toList();
    }
}
