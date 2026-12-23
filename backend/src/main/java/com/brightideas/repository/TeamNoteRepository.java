package com.brightideas.repository;

import com.brightideas.entity.TeamNote;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface TeamNoteRepository extends MongoRepository<TeamNote, String> { }
