package com.brightideas.repository;

import com.brightideas.entity.AdminAction;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AdminActionRepository extends MongoRepository<AdminAction, String> { }
