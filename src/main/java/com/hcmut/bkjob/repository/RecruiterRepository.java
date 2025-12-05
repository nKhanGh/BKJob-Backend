package com.hcmut.bkjob.repository;

import com.hcmut.bkjob.entity.Recruiter;
import com.hcmut.bkjob.entity.User;
import feign.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RecruiterRepository extends JpaRepository<Recruiter, UUID> {
    List<Recruiter> findAllByCompanyNameContainingIgnoreCase(String companyName);
}
