package com.brightideas.repository;

import com.brightideas.entity.Notification;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface NotificationRepository extends MongoRepository<Notification, String> {
    List<Notification> findByUserIdOrderByCreatedAtDesc(String userId, Pageable page);
    long countByUserIdAndReadFalse(String userId);
    long countByUserIdAndTypeAndReadFalse(String userId, String type);
}
