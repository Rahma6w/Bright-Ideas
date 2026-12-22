package com.ideaworkshop.auth.admin;

import com.ideaworkshop.auth.security.AuthPrincipal;
import com.ideaworkshop.auth.user.AccountStatus;
import com.ideaworkshop.auth.user.Role;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Routes /api/admin/users. L'accès est limité au rôle ADMIN dans SecurityConfig. */
@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final AdminUserService service;

    public AdminUserController(AdminUserService service) {
        this.service = service;
    }

    @GetMapping
    public PageResponse<AdminUserResponse> search(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) AccountStatus status,
            @RequestParam(required = false) Role role,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return service.search(query, status, role, page, size);
    }

    @GetMapping("/{id}")
    public AdminUserResponse get(@PathVariable String id) {
        return service.get(id);
    }

    @PostMapping("/{id}/suspend")
    public AdminUserResponse suspend(@PathVariable String id, @AuthenticationPrincipal AuthPrincipal admin) {
        return service.suspend(admin.userId(), id);
    }

    @PostMapping("/{id}/reactivate")
    public AdminUserResponse reactivate(@PathVariable String id) {
        return service.reactivate(id);
    }
}
