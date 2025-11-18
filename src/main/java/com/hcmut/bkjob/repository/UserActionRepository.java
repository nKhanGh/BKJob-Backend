package com.hcmut.bkjob.repository;

import com.hcmut.bkjob.entity.UserAction;
import com.hcmut.bkjob.enums.UserType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface UserActionRepository extends JpaRepository<UserAction, UUID>, JpaSpecificationExecutor<UserAction> {
    Page<UserAction> findAllByActorType(UserType userType, Pageable pageable);
}
