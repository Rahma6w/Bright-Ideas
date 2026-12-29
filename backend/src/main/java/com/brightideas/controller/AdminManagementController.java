package com.brightideas.controller;

/* Bright Ideas — Contrôleur REST (AdminManagementController) exposant les endpoints HTTP de ce module. */
import com.brightideas.dto.AdminPage;
import com.brightideas.dto.AdminPostRow;
import com.brightideas.dto.AdminUserRow;
import com.brightideas.entity.AccountStatus;
import com.brightideas.entity.PostStatus;
import com.brightideas.entity.Role;
import com.brightideas.entity.User;
import com.brightideas.service.AdminManagementService;
import com.brightideas.service.AdminActionLog;
import com.brightideas.service.AdminService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import static com.brightideas.controller.CurrentUser.userId;

/** Members and ideas management for staff (Elaa's administration, ported). Every route checks the ADMIN role. */
@RestController @RequestMapping("/api/admin")
/** Définition de class AdminManagementController. */
public class AdminManagementController {
    private final AdminService admin; private final AdminManagementService management; private final AdminActionLog log;
    public AdminManagementController(AdminService admin, AdminManagementService management, AdminActionLog log) { this.admin = admin; this.management = management; this.log = log; }

    /** Endpoint HTTP (@GetMapping) traitant cette requête REST. */
    @GetMapping("/users")
    public AdminPage<AdminUserRow> users(@RequestParam(required = false) String query, @RequestParam(required = false) AccountStatus status,
                                         @RequestParam(required = false) Role role, @RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "20") int size, @AuthenticationPrincipal Jwt jwt) {
        admin.requireAdmin(userId(jwt));
        return management.searchUsers(query, status, role, page, size);
    }
    /** Endpoint HTTP (@PostMapping) traitant cette requête REST. */
    @PostMapping("/users/{id}/suspend")
    /** Méthode suspend : exécute cette opération métier. */
    public AdminUserRow suspend(@PathVariable String id, @AuthenticationPrincipal Jwt jwt) {
        User staff = admin.requireAdmin(userId(jwt));
        return management.suspend(staff.getUserId(), id);
    }
    /** Endpoint HTTP (@PostMapping) traitant cette requête REST. */
    @PostMapping("/users/{id}/reactivate")
    /** Méthode reactivate : exécute cette opération métier. */
    public AdminUserRow reactivate(@PathVariable String id, @AuthenticationPrincipal Jwt jwt) {
        User staff = admin.requireAdmin(userId(jwt));
        return management.reactivate(staff.getUserId(), id);
    }
    /** Endpoint HTTP (@GetMapping) traitant cette requête REST. */
    @GetMapping("/posts")
    public AdminPage<AdminPostRow> posts(@RequestParam(required = false) String query, @RequestParam(required = false) String category,
                                         @RequestParam(required = false) PostStatus status, @RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "20") int size, @AuthenticationPrincipal Jwt jwt) {
        admin.requireAdmin(userId(jwt));
        return management.searchPosts(query, category, status, page, size);
    }
    /** Endpoint HTTP (@PostMapping) traitant cette requête REST. */
    @PostMapping("/posts/{id}/hide")
    public AdminPostRow hide(@PathVariable String id, @AuthenticationPrincipal Jwt jwt) { return management.hide(admin.requireAdmin(userId(jwt)).getUserId(), id); }
    /** Endpoint HTTP (@PostMapping) traitant cette requête REST. */
    @PostMapping("/posts/{id}/restore")
    public AdminPostRow restore(@PathVariable String id, @AuthenticationPrincipal Jwt jwt) { return management.restore(admin.requireAdmin(userId(jwt)).getUserId(), id); }

    /** The staff history, newest first. type (optional): SUSPEND_MEMBER, REACTIVATE_MEMBER, HIDE_IDEA, RESTORE_IDEA, REPORT_DECISION, BADGE_DECISION. */
    @GetMapping("/history")
    public com.brightideas.dto.AdminPage<com.brightideas.dto.AdminActionRow> history(@RequestParam(required = false) String status, @RequestParam(defaultValue = "0") int page,
                                                                                  @RequestParam(defaultValue = "8") int size, @AuthenticationPrincipal Jwt jwt) {
        admin.requireAdmin(userId(jwt));
        return log.history(status, page, size);
    }
}
