package com.brightideas.repository;

import com.brightideas.entity.SavedPost;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface SavedPostRepository extends MongoRepository<SavedPost, String> {
    List<SavedPost> findByUserIdOrderBySavedAtDesc(String userId);
}
