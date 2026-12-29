package com.brightideas.service;

import com.brightideas.dto.ReportSubmissionRequest;
import com.brightideas.entity.AccountStatus;
import com.brightideas.entity.Post;
import com.brightideas.entity.Report;
import com.brightideas.entity.ReportTarget;
import com.brightideas.entity.User;
import com.brightideas.repository.ReportRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

/**
 * Sprint 2 - Service métier des signalements utilisateur (idées et profils).
 * Empêche l'auto-signalement et les doublons grâce à la vérification avant insertion.
 */
@Service
/** Définition de class ReportSubmissionService. */
public class ReportSubmissionService {
    private final ReportRepository reportRepository;
    private final PostService postService;
    private final UserService userService;

    public ReportSubmissionService(ReportRepository reportRepository, PostService postService, UserService userService) {
        this.reportRepository = reportRepository;
        this.postService = postService;
        this.userService = userService;
    }

    /** Vérifie que l'idée est visible et n'appartient pas au signaleur avant d'enregistrer le signalement. */
    public void reportPost(String postId, ReportSubmissionRequest request, String reporterId) {
        userService.getActiveUser(reporterId);
        Post post = postService.visiblePost(postId, reporterId);
        if (post.getUserId().equals(reporterId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You cannot report your own idea.");
        }
        save(ReportTarget.POST, postId, request, reporterId);
    }

    /** Vérifie que le profil cible est actif et distinct du signaleur avant d'enregistrer le signalement. */
    public void reportProfile(String profileId, ReportSubmissionRequest request, String reporterId) {
        userService.getActiveUser(reporterId);
        if (profileId.equals(reporterId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You cannot report your own profile.");
        }
        User profile = userService.getUser(profileId);
        if (profile.getStatus() != AccountStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found.");
        }
        save(ReportTarget.PROFILE, profileId, request, reporterId);
    }

    /** Méthode save : exécute cette opération métier. */
    private void save(ReportTarget targetType, String targetId, ReportSubmissionRequest request, String reporterId) {
        if (reportRepository.existsByReporterIdAndTargetTypeAndTargetId(reporterId, targetType, targetId)) {
            throw new ConflictException("report", "You have already reported this item.");
        }
        String details = request.details() == null ? null : request.details().trim();
        reportRepository.save(new Report(targetType, targetId, request.reason().name(),
            details == null || details.isEmpty() ? null : details, reporterId, LocalDateTime.now()));
    }
}
