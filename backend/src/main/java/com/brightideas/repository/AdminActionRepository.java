package com.brightideas.repository;

/* Bright Ideas — Dépôt Spring Data MongoDB (AdminActionRepository) gérant l'accès aux documents. */
import com.brightideas.entity.AdminAction;
import org.springframework.data.mongodb.repository.MongoRepository;

/** Définition de interface AdminActionRepository. */
public interface AdminActionRepository extends MongoRepository<AdminAction, String> { }
