package com.brightideas;

import com.brightideas.dto.ReportSubmissionRequest;
import com.brightideas.entity.AccountStatus;
import com.brightideas.entity.Post;
import com.brightideas.entity.Report;
import com.brightideas.entity.ReportReason;
import com.brightideas.entity.ReportTarget;
import com.brightideas.entity.User;
import com.brightideas.repository.ReportRepository;
import com.brightideas.service.ConflictException;
import com.brightideas.service.PostService;
import com.brightideas.service.ReportSubmissionService;
import com.brightideas.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ReportSubmissionServiceTest {
    private ReportRepository reports;
    private PostService posts;
    private UserService users;
    private ReportSubmissionService service;

    @BeforeEach
    void setUp() {
        reports = mock(ReportRepository.class);
        posts = mock(PostService.class);
        users = mock(UserService.class);
        service = new ReportSubmissionService(reports, posts, users);
    }

    @Test
    void reportsAnotherMembersIdeaWithTrimmedDetails() {
        Post post = mock(Post.class);
        when(post.getUserId()).thenReturn("author");
        when(posts.visiblePost("idea-1", "reporter")).thenReturn(post);

        service.reportPost("idea-1", new ReportSubmissionRequest(ReportReason.SPAM, "  Repeated links  "), "reporter");

        verify(reports).save(argThat(report ->
            report.getTargetType() == ReportTarget.POST
                && report.getTargetId().equals("idea-1")
                && report.getReporterId().equals("reporter")
                && report.getReason().equals("SPAM")
                && report.getDetails().equals("Repeated links")
        ));
    }

    @Test
    void reportsAnotherActiveMembersProfile() {
        User profile = mock(User.class);
        when(profile.getStatus()).thenReturn(AccountStatus.ACTIVE);
        when(users.getUser("profile-1")).thenReturn(profile);

        service.reportProfile("profile-1", new ReportSubmissionRequest(ReportReason.HARASSMENT, null), "reporter");

        verify(reports).save(argThat(report ->
            report.getTargetType() == ReportTarget.PROFILE
                && report.getTargetId().equals("profile-1")
                && report.getReporterId().equals("reporter")
                && report.getReason().equals("HARASSMENT")
                && report.getDetails() == null
        ));
    }

    @Test
    void rejectsReportingYourOwnProfile() {
        assertThrows(ResponseStatusException.class,
            () -> service.reportProfile("reporter", new ReportSubmissionRequest(ReportReason.OTHER, null), "reporter"));

        verify(users, never()).getUser(any());
        verify(reports, never()).save(any(Report.class));
    }

    @Test
    void rejectsDuplicateReportsForTheSameTarget() {
        Post post = mock(Post.class);
        when(post.getUserId()).thenReturn("author");
        when(posts.visiblePost("idea-1", "reporter")).thenReturn(post);
        when(reports.existsByReporterIdAndTargetTypeAndTargetId("reporter", ReportTarget.POST, "idea-1")).thenReturn(true);

        assertThrows(ConflictException.class,
            () -> service.reportPost("idea-1", new ReportSubmissionRequest(ReportReason.SPAM, null), "reporter"));

        verify(reports, never()).save(any(Report.class));
    }
}
