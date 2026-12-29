package com.brightideas.repository;

/* Bright Ideas — Dépôt Spring Data MongoDB (UserRepository) gérant l'accès aux documents. */
import com.brightideas.entity.AccountStatus;
import com.brightideas.entity.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional;

/** Définition de interface UserRepository. */
public interface UserRepository extends MongoRepository<User, String> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
    Optional<User> findByUsername(String username);
    List<User> findTop3ByStatusOrderByReputationDesc(AccountStatus status);
}
