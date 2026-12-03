package com.brightideas.repository;

import com.brightideas.entity.Comment;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CommentRepository extends MongoRepository<Comment, String> {

    List<Comment> findByIdeaId(String ideaId, Pageable pageable);

    long countByAuthorId(String authorId);
}
