package com.brightideas.repository;

import com.brightideas.entity.BadgeRequest;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface BadgeRequestRepository extends MongoRepository<BadgeRequest, String> { }
