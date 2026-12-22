package com.brightideas.repository;

import com.brightideas.entity.Report;
import com.brightideas.entity.ReportTarget;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ReportRepository extends MongoRepository<Report, String> {
    boolean existsByReporterIdAndTargetTypeAndTargetId(String reporterId, ReportTarget targetType, String targetId);
}
