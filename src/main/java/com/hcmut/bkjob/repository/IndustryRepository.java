package com.hcmut.bkjob.repository;

import com.hcmut.bkjob.entity.Industry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface IndustryRepository extends JpaRepository<Industry, UUID> {
}