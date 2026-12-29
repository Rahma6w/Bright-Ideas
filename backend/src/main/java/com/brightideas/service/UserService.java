package com.brightideas.service;

/* Bright Ideas — Service métier (UserService) implémentant les règles applicatives et validations. */
import com.brightideas.dto.UserSummary;
import com.brightideas.entity.AccountStatus;
import com.brightideas.entity.User;
import com.brightideas.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@Service
/** Définition de class UserService. */
public class UserService {
    private final UserRepository userRepository;
    public UserService(UserRepository userRepository) { this.userRepository = userRepository; }

    /** The signed-in user, who must still exist and be allowed to act. */
    public User getActiveUser(String userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authenticated user does not exist."));
        if (user.getStatus() != AccountStatus.ACTIVE) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This account is not active.");
        return user;
    }
    /** Méthode getUser : exécute cette opération métier. */
    public User getUser(String userId) {
        return userRepository.findById(userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found."));
    }
    /** One query for all the authors shown on a page. */
    public Map<String, UserSummary> summaries(Collection<String> userIds) {
        Map<String, UserSummary> summaries = new HashMap<>();
        userRepository.findAllById(new HashSet<>(userIds)).forEach(user -> summaries.put(user.getUserId(), UserSummary.from(user)));
        userIds.forEach(id -> summaries.computeIfAbsent(id, missing -> new UserSummary(missing, "Former member", "former-member", null, "", 0)));
        return summaries;
    }
    /** Méthode topContributors : exécute cette opération métier. */
    public List<UserSummary> topContributors() {
        return userRepository.findTop3ByStatusOrderByReputationDesc(AccountStatus.ACTIVE).stream().map(UserSummary::from).toList();
    }
}
