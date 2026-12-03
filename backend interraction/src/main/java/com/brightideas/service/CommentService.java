package com.brightideas.service;

import com.brightideas.dto.CommentResponse;
import com.brightideas.entity.Comment;
import com.brightideas.entity.Idea;
import com.brightideas.entity.User;
import com.brightideas.mapper.UserMapper;
import com.brightideas.repository.CommentRepository;
import com.brightideas.repository.IdeaRepository;
import com.brightideas.repository.UserRepository;
import com.brightideas.exception.NotFoundException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class CommentService {

    private static final int MAX_LIMIT = 100;
    private static final long REPUTATION_PER_REPLY = 2;

    private final IdeaService ideaService;
    private final IdeaRepository ideaRepository;
    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final BadgeService badgeService;

    public CommentService(
            IdeaService ideaService,
            IdeaRepository ideaRepository,
            CommentRepository commentRepository,
            UserRepository userRepository,
            BadgeService badgeService) {
        this.ideaService = ideaService;
        this.ideaRepository = ideaRepository;
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
        this.badgeService = badgeService;
    }

    /**
     * The most recent "limit" replies of an idea, oldest first (the order the drawer displays).
     * The idea's replyCount holds the full total, so the UI can tell how many older replies exist.
     */
    public List<CommentResponse> list(String ideaId, int limit) {
        ideaService.findOrThrow(ideaId);
        int safeLimit = Math.min(Math.max(1, limit), MAX_LIMIT);
        List<Comment> latest = new ArrayList<>(commentRepository.findByIdeaId(
                ideaId, PageRequest.of(0, safeLimit, Sort.by(Sort.Direction.DESC, "createdAt"))));
        Collections.reverse(latest);
        return toResponses(latest);
    }

    public CommentResponse create(String authorId, String ideaId, String body) {
        Idea idea = ideaService.findOrThrow(ideaId);
        userRepository.findById(authorId).orElseThrow(() -> new NotFoundException("User not found."));

        Comment comment = new Comment();
        comment.setIdeaId(ideaId);
        comment.setAuthorId(authorId);
        comment.setBody(body.trim());
        Comment saved = commentRepository.save(comment);

        ideaRepository.incrementCounters(ideaId, 0, 0, 1);
        if (!idea.getAuthorId().equals(authorId)) {
            userRepository.addReputation(idea.getAuthorId(), REPUTATION_PER_REPLY);
            badgeService.evaluate(idea.getAuthorId());
        }
        badgeService.evaluate(authorId);
        return toResponses(List.of(saved)).get(0);
    }

    private List<CommentResponse> toResponses(List<Comment> comments) {
        Set<String> authorIds = comments.stream().map(Comment::getAuthorId).collect(Collectors.toSet());
        Map<String, User> authors = userRepository.findAllById(authorIds).stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));
        return comments.stream()
                .map(comment -> new CommentResponse(
                        comment.getId(),
                        comment.getIdeaId(),
                        authors.containsKey(comment.getAuthorId())
                                ? UserMapper.toResponse(authors.get(comment.getAuthorId()))
                                : null,
                        comment.getBody(),
                        comment.getCreatedAt()))
                .toList();
    }
}
