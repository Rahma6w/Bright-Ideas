package com.brightideas.repository;

import com.brightideas.entity.TeamItem;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface TeamItemRepository extends MongoRepository<TeamItem, String> {
    List<TeamItem> findByPostIdOrderByCreatedAtAsc(String postId);
    long countByPostId(String postId);
    void deleteByPostId(String postId);
}
