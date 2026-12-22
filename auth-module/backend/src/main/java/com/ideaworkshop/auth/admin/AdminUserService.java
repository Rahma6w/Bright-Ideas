package com.ideaworkshop.auth.admin;

import com.ideaworkshop.auth.error.ApiException;
import com.ideaworkshop.auth.user.AccountStatus;
import com.ideaworkshop.auth.user.Role;
import com.ideaworkshop.auth.user.User;
import com.ideaworkshop.auth.user.UserRepository;
import java.time.Clock;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/** Gestion des comptes par un administrateur : recherche, détail, suspension, réactivation. */
@Service
public class AdminUserService {

    static final int MAX_PAGE_SIZE = 50;

    private final UserRepository users;
    private final MongoTemplate mongo;
    private final Clock clock;

    public AdminUserService(UserRepository users, MongoTemplate mongo, Clock clock) {
        this.users = users;
        this.mongo = mongo;
        this.clock = clock;
    }

    public PageResponse<AdminUserResponse> search(String text, AccountStatus status, Role role, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);

        Query filter = new Query();
        if (text != null && !text.isBlank()) {
            String pattern = SearchText.escape(text);
            filter.addCriteria(new Criteria().orOperator(
                    Criteria.where("fullName").regex(pattern, "i"),
                    Criteria.where("email").regex(pattern, "i")));
        }
        if (status == AccountStatus.SUSPENDED) {
            filter.addCriteria(Criteria.where("status").is(AccountStatus.SUSPENDED));
        } else if (status == AccountStatus.ACTIVE) {
            // Les anciens comptes n'ont pas de champ status : ils comptent comme actifs.
            filter.addCriteria(Criteria.where("status").ne(AccountStatus.SUSPENDED));
        }

        if (role != null) {
            filter.addCriteria(Criteria.where("role").is(role));
        }

        long total = mongo.count(Query.of(filter).limit(-1).skip(-1), User.class);
        List<AdminUserResponse> items = mongo.find(
                        Query.of(filter).with(PageRequest.of(safePage, safeSize,
                                Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by("id")))),
                        User.class)
                .stream().map(AdminUserResponse::of).toList();
        int totalPages = (int) Math.ceil((double) total / safeSize);
        return new PageResponse<>(items, safePage, safeSize, total, totalPages);
    }

    public AdminUserResponse get(String id) {
        return AdminUserResponse.of(find(id));
    }

    public AdminUserResponse suspend(String adminId, String targetId) {
        User user = find(targetId);
        SuspensionRules.checkCanSuspend(adminId, targetId, user.getRole());
        if (!user.isSuspended()) {
            user.suspend(clock.instant());
            users.save(user);
        }
        return AdminUserResponse.of(user);
    }

    public AdminUserResponse reactivate(String targetId) {
        User user = find(targetId);
        if (user.isSuspended()) {
            user.reactivate(clock.instant());
            users.save(user);
        }
        return AdminUserResponse.of(user);
    }

    private User find(String id) {
        return users.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));
    }
}
