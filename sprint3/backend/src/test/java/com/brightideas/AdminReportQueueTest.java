package com.brightideas;

import com.brightideas.dto.ReportPage;
import com.brightideas.dto.UserSummary;
import com.brightideas.entity.Report;
import com.brightideas.entity.ReportTarget;
import com.brightideas.repository.BadgeRequestRepository;
import com.brightideas.repository.CommentRepository;
import com.brightideas.repository.PostRepository;
import com.brightideas.repository.ReportRepository;
import com.brightideas.repository.UserRepository;
import com.brightideas.service.AdminService;
import com.brightideas.service.UserService;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyIterable;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.Mockito.*;

class AdminReportQueueTest {
    @Test
    void includesProfileReportsAndTheirDetailsInTheModerationQueue() {
        UserRepository users = mock(UserRepository.class);
        PostRepository posts = mock(PostRepository.class);
        CommentRepository comments = mock(CommentRepository.class);
        BadgeRequestRepository badgeRequests = mock(BadgeRequestRepository.class);
        ReportRepository reports = mock(ReportRepository.class);
        UserService userService = mock(UserService.class);
        Report report = new Report(
            ReportTarget.PROFILE, "profile-1", "HARASSMENT", "Repeated abusive messages",
            "reporter-1", LocalDateTime.now()
        );
        when(reports.findAll()).thenReturn(List.of(report));
        when(posts.findAllById(anyIterable())).thenReturn(List.of());
        when(comments.findAllById(anyIterable())).thenReturn(List.of());
        when(userService.summaries(anySet())).thenReturn(Map.of(
            "profile-1", new UserSummary("profile-1", "Target Member", "target", null, "", 0),
            "reporter-1", new UserSummary("reporter-1", "Reporter", "reporter", null, "", 0)
        ));

        AdminService adminService = new AdminService(users, posts, comments, badgeRequests, reports, userService);

        ReportPage page = adminService.reports("all", "abusive", 0, 8);

        assertEquals(1, page.total());
        assertEquals("Profile #file-1", page.items().get(0).itemLabel());
        assertEquals("@target · Target Member", page.items().get(0).targetTitle());
        assertEquals("Repeated abusive messages", page.items().get(0).details());
        verify(userService).summaries(anySet());
    }
}
