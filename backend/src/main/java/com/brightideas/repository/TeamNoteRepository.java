package com.brightideas.repository;

/* Bright Ideas — Dépôt Spring Data MongoDB (TeamNoteRepository) gérant l'accès aux documents. */
import com.brightideas.entity.TeamNote;
import org.springframework.data.mongodb.repository.MongoRepository;

/** Définition de interface TeamNoteRepository. */
public interface TeamNoteRepository extends MongoRepository<TeamNote, String> { }
