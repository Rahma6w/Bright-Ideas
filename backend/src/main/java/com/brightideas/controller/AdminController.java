package com.brightideas.controller;

import com.brightideas.dto.*;
import com.brightideas.entity.AdminAction;
import com.brightideas.entity.User;
import com.brightideas.service.AdminActionLog;
import com.brightideas.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import static com.brightideas.controller.CurrentUser.userId;

/** The staff dashboard. Every route checks that the caller is an active member with the ADMIN role (403 otherwise). */
@RestController @RequestMapping("/api/admin")
public class AdminController {
    private final AdminService adminService; private final AdminActionLog log;
    public AdminController(AdminService adminService, AdminActionLog log) { this.adminService = adminService; this.log = log; }

    /** range: 30d, 90d or ytd. */
    @GetMapping("/overview")
    public AdminOverview overview(@RequestParam(defaultValue = "30d") String range, @AuthenticationPrincipal Jwt jwt) {
        adminService.requireAdmin(userId(jwt));
        return adminService.overview(range);
    }

    @GetMapping("/badge-requests")
    public BadgeQueue badgeRequests(@AuthenticationPrincipal Jwt jwt) {
        adminService.requireAdmin(userId(jwt));
        return adminService.badgeQueue();
    }

    @PutMapping("/badge-requests/{requestId}")
    public BadgeRequestResponse decideBadge(@PathVariable String requestId, @Valid @RequestBody BadgeDecisionRequest request, @AuthenticationPrincipal Jwt jwt) {
        User admin = adminService.requireAdmin(userId(jwt));
        BadgeRequestResponse result = adminService.decideBadge(requestId, request.status(), admin.getUserId());
        log.record(admin.getUserId(), AdminAction.Type.BADGE_DECISION, "BADGE_REQUEST", requestId, "Badge request set to " + request.status());
        return result;
    }

    /** status: all, OPEN, IN_REVIEW or RESOLVED. Example: /api/admin/reports?status=OPEN&search=spam&page=0&size=8 */
    @GetMapping("/reports")
    public ReportPage reports(@RequestParam(defaultValue = "all") String status, @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "8") int size, @AuthenticationPrincipal Jwt jwt) {
        adminService.requireAdmin(userId(jwt));
        return adminService.reports(status, search, page, size);
    }

    @PutMapping("/reports/{reportId}")
    public ReportResponse decideReport(@PathVariable String reportId, @Valid @RequestBody ReportDecisionRequest request, @AuthenticationPrincipal Jwt jwt) {
        User admin = adminService.requireAdmin(userId(jwt));
        ReportResponse result = adminService.decideReport(reportId, request.status(), admin.getUserId());
        log.record(admin.getUserId(), AdminAction.Type.REPORT_DECISION, "REPORT", reportId, result.itemLabel() + " set to " + request.status());
        return result;
    }
}
