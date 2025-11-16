package com.hcmut.bkjob.repository;

import com.hcmut.bkjob.entity.UserAction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface UserActionRepository extends JpaRepository<UserAction, UUID>, JpaSpecificationExecutor<UserAction> {
}
