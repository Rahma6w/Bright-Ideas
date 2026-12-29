package com.brightideas.repository;

/* Bright Ideas — Dépôt Spring Data MongoDB (BadgeRequestRepository) gérant l'accès aux documents. */
import com.brightideas.entity.BadgeRequest;
import org.springframework.data.mongodb.repository.MongoRepository;

/** Définition de interface BadgeRequestRepository. */
public interface BadgeRequestRepository extends MongoRepository<BadgeRequest, String> { }
