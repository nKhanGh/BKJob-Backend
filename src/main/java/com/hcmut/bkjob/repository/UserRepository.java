package com.hcmut.bkjob.repository;

import com.hcmut.bkjob.entity.User;
import com.hcmut.bkjob.enums.UserStatus;
import com.hcmut.bkjob.enums.UserType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);
    void deleteByStatusAndCreatedAtBefore(UserStatus status, Instant createdAt);
    boolean existsByEmail(String email);
    boolean existsByPhoneNumber(String phone);
    long countByTypeAndCreatedAtBeforeAndStatus(UserType type, Instant createdAtBefore, UserStatus status);
}
