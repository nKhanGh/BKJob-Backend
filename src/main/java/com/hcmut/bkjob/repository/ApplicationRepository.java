package com.hcmut.bkjob.repository;

import com.hcmut.bkjob.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, UUID> {
    Integer countAllByJobId(UUID jobId);
}