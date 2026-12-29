package com.brightideas.repository;

/* Bright Ideas — Dépôt Spring Data MongoDB (NotificationRepository) gérant l'accès aux documents. */
import com.brightideas.entity.Notification;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

/** Définition de interface NotificationRepository. */
public interface NotificationRepository extends MongoRepository<Notification, String> {
    List<Notification> findByUserIdOrderByCreatedAtDesc(String userId, Pageable page);
    long countByUserIdAndReadFalse(String userId);
    long countByUserIdAndTypeAndReadFalse(String userId, String type);
}
