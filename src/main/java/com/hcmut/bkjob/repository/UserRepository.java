package com.hcmut.bkjob.repository;

import com.hcmut.bkjob.entity.User;
import com.hcmut.bkjob.enums.UserStatus;
import com.hcmut.bkjob.enums.UserType;
import feign.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID>, JpaSpecificationExecutor<User> {
    Optional<User> findByEmail(String email);
    void deleteByStatusAndCreatedAtBefore(UserStatus status, Instant createdAt);
    long countByTypeAndCreatedAtBeforeAndStatus(UserType type, Instant createdAtBefore, UserStatus status);
    long countByTypeAndCreatedAtBetweenAndStatus(UserType type, Instant createdAtBefore, Instant createdAtAfter, UserStatus status);
    long countByTypeAndCreatedAtAfterAndStatus(UserType type, Instant createdAtBefore, UserStatus status);
    long countByTypeAndStatus(UserType userType, UserStatus status);
    List<User> findAllByEmailContainingIgnoreCase(String emailPart);
    @Query("""
        SELECT u FROM User u
        LEFT JOIN u.recruiter r
        LEFT JOIN u.jobSeeker j
        WHERE (
            LOWER(r.companyName) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(j.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
        )
        AND u.email <> :currentEmail
    """)
    List<User> searchUsers(@Param("keyword") String keyword,
                           @Param("currentEmail") String currentEmail);


    @Query("""
        SELECT r.user
        FROM Recruiter r
        LEFT JOIN r.jobs j
        LEFT JOIN j.applications a
        GROUP BY r.user
        ORDER BY COUNT(a) DESC
    """)
    Page<User> rankingCompanyByApplications(Pageable pageable);

}
