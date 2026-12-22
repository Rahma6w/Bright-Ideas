package com.ideaworkshop.auth.admin;

import com.ideaworkshop.auth.security.AuthPrincipal;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Routes /api/admin/publications. L'accès est limité au rôle ADMIN dans SecurityConfig. */
@RestController
@RequestMapping("/api/admin/publications")
public class AdminPublicationController {

    private final AdminPublicationService service;

    public AdminPublicationController(AdminPublicationService service) {
        this.service = service;
    }

    @GetMapping
    public PageResponse<AdminPublicationResponse> search(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String visibility,
            @RequestParam(required = false) PublicationStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return service.search(query, category, visibility, status, page, size);
    }

    @GetMapping("/categories")
    public List<String> categories() {
        return service.categories();
    }

    @GetMapping("/{id}")
    public AdminPublicationResponse get(@PathVariable String id) {
        return service.get(id);
    }

    @PostMapping("/{id}/hide")
    public AdminPublicationResponse hide(@PathVariable String id, @AuthenticationPrincipal AuthPrincipal admin) {
        return service.hide(admin.userId(), id);
    }

    @PostMapping("/{id}/restore")
    public AdminPublicationResponse restore(@PathVariable String id) {
        return service.restore(id);
    }
}
