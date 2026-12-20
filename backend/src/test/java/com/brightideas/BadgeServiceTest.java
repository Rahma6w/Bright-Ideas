package com.brightideas;

import com.brightideas.dto.BadgeProgressResponse;
import com.brightideas.entity.*;
import com.brightideas.repository.CommentRepository;
import com.brightideas.repository.PostRepository;
import com.brightideas.repository.ReactionRepository;
import com.brightideas.repository.UserRepository;
import com.brightideas.service.BadgeService;
import com.brightideas.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BadgeServiceTest {
    @Mock PostRepository postRepository;
    @Mock CommentRepository commentRepository;
    @Mock ReactionRepository reactionRepository;
    @Mock UserRepository userRepository;
    @Mock UserService userService;
    @Mock MongoTemplate mongoTemplate;

    private BadgeService badgeService;
    private User user;

    @BeforeEach
    void setUp() {
        badgeService = new BadgeService(postRepository, commentRepository, reactionRepository, userRepository, userService, mongoTemplate);
        user = new User("Test Member", "tester", "tester@example.test", "hash", Role.USER);
        when(userService.getActiveUser("member-1")).thenReturn(user);
    }

    @Test
    void reportsActionProgressAndPersistsOnlyEarnedBadges() {
        when(postRepository.countByUserIdAndStatusAndVisibility("member-1", PostStatus.ACTIVE, Visibility.PUBLIC)).thenReturn(10L);
        when(commentRepository.countByUserId("member-1")).thenReturn(25L);
        when(commentRepository.countByUserIdAndWarmWelcomeTrue("member-1")).thenReturn(10L);
        when(postRepository.findByUserId("member-1")).thenReturn(List.of(idea("own-idea", "member-1")));

        List<Reaction> givenFires = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            givenFires.add(new Reaction("supported-" + (i % 7), "member-1", ReactionType.FIRE));
        }
        when(reactionRepository.findByUserIdAndTypeOrderByCreatedAtDesc("member-1", ReactionType.FIRE)).thenReturn(givenFires);
        when(postRepository.findAllById(anyIterable())).thenReturn(
            List.of(idea("supported-0", "creator-0"), idea("supported-1", "creator-1"),
                idea("supported-2", "creator-2"), idea("supported-3", "creator-3"),
                idea("supported-4", "creator-4"), idea("supported-5", "creator-5"),
                idea("supported-6", "creator-6"))
        );
        when(reactionRepository.findByPostIdIn(anySet())).thenReturn(List.of(
            new Reaction("own-idea", "supporter-1", ReactionType.FIRE),
            new Reaction("own-idea", "supporter-2", ReactionType.FIRE),
            new Reaction("own-idea", "supporter-3", ReactionType.FIRE),
            new Reaction("own-idea", "supporter-4", ReactionType.FIRE),
            new Reaction("own-idea", "supporter-5", ReactionType.FIRE),
            new Reaction("own-idea", "supporter-6", ReactionType.FIRE),
            new Reaction("own-idea", "supporter-7", ReactionType.FIRE),
            new Reaction("own-idea", "supporter-8", ReactionType.FIRE),
            new Reaction("own-idea", "supporter-9", ReactionType.FIRE),
            new Reaction("own-idea", "supporter-10", ReactionType.FIRE)
        ));

        List<BadgeProgressResponse> result = badgeService.getProgress("member-1");

        assertEquals(8, result.size());
        assertEquals(6, result.stream().filter(BadgeProgressResponse::earned).count());
        assertBadge(result, "community-builder", 10, true);
        assertBadge(result, "breakthrough-thinker", 10, false);
        assertBadge(result, "golden-supporter", 10, true);
        assertBadge(result, "idea-champion", 7, false);
        verify(mongoTemplate).updateFirst(any(Query.class), any(Update.class), eq(User.class));
    }

    @Test
    void doesNotAwardBadgesBeforeThresholdsAreMet() {
        when(postRepository.countByUserIdAndStatusAndVisibility("member-1", PostStatus.ACTIVE, Visibility.PUBLIC)).thenReturn(0L);
        when(commentRepository.countByUserId("member-1")).thenReturn(0L);
        when(commentRepository.countByUserIdAndWarmWelcomeTrue("member-1")).thenReturn(0L);
        when(postRepository.findByUserId("member-1")).thenReturn(List.of());
        when(reactionRepository.findByUserIdAndTypeOrderByCreatedAtDesc("member-1", ReactionType.FIRE)).thenReturn(List.of());

        List<BadgeProgressResponse> result = badgeService.getProgress("member-1");

        assertTrue(result.stream().noneMatch(BadgeProgressResponse::earned));
        verify(mongoTemplate, never()).updateFirst(any(Query.class), any(Update.class), eq(User.class));
    }

    private static Post idea(String id, String authorId) {
        Post post = mock(Post.class);
        when(post.getPostId()).thenReturn(id);
        when(post.getUserId()).thenReturn(authorId);
        when(post.getStatus()).thenReturn(PostStatus.ACTIVE);
        when(post.getVisibility()).thenReturn(Visibility.PUBLIC);
        return post;
    }

    private static void assertBadge(List<BadgeProgressResponse> badges, String id, int progress, boolean earned) {
        BadgeProgressResponse badge = badges.stream().filter(item -> item.id().equals(id)).findFirst().orElseThrow();
        assertEquals(progress, badge.progress());
        assertEquals(earned, badge.earned());
    }
}
