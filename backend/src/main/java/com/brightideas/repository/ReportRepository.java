package com.brightideas.repository;

/* Bright Ideas — Dépôt Spring Data MongoDB (ReportRepository) gérant l'accès aux documents. */
import com.brightideas.entity.Report;
import com.brightideas.entity.ReportTarget;
import org.springframework.data.mongodb.repository.MongoRepository;

/** Définition de interface ReportRepository. */
public interface ReportRepository extends MongoRepository<Report, String> {
    boolean existsByReporterIdAndTargetTypeAndTargetId(String reporterId, ReportTarget targetType, String targetId);
}
