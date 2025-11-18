package com.hcmut.bkjob.repository;

import com.hcmut.bkjob.entity.Report;
import com.hcmut.bkjob.enums.ReportType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReportRepository extends JpaRepository<Report, UUID>, JpaSpecificationExecutor<Report> {
    Optional<Report> findByReporter_IdAndTargetId(UUID reporterId, UUID targetId);
}
