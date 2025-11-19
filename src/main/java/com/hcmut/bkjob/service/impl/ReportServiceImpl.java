package com.hcmut.bkjob.service.impl;

import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.request.ReportFilterRequest;
import com.hcmut.bkjob.dto.request.ReportRequest;
import com.hcmut.bkjob.dto.response.ReportDashboardResponse;
import com.hcmut.bkjob.dto.response.ReportResponse;
import com.hcmut.bkjob.entity.Report;
import com.hcmut.bkjob.entity.User;
import com.hcmut.bkjob.enums.ReportStatus;
import com.hcmut.bkjob.enums.ReportType;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.mapper.ReportMapper;
import com.hcmut.bkjob.repository.JobRepository;
import com.hcmut.bkjob.repository.ReportRepository;
import com.hcmut.bkjob.repository.UserRepository;
import com.hcmut.bkjob.service.ReportService;
import com.hcmut.bkjob.service.UserService;
import jakarta.persistence.criteria.Predicate;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ReportServiceImpl implements ReportService {
    ReportRepository reportRepository;
    ReportMapper reportMapper;
    UserService userService;
    JobRepository  jobRepository;
    UserRepository userRepository;

    @Override
    public ReportResponse getReport(UUID reportId) {
        Report report = reportRepository.findById(reportId).orElseThrow(() -> new AppException(ErrorCode.REPORT_NOT_FOUND));
        return reportMapper.toReportResponse(report);
    }

    @Override
    public List<ReportResponse> getReports() {
        return reportRepository.findAll().stream().map(reportMapper::toReportResponse).toList();
    }

    @Override
    public ReportResponse createReport(ReportRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User reporter = userRepository.findByEmail(email).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        UUID targetId = request.getTargetId();
        ReportType type = request.getTargetType();
        Optional<Report> oldReport = reportRepository.findByReporter_IdAndTargetId(reporter.getId(), targetId);
        if (oldReport.isPresent()) {
            Instant sevenDaysAgo = Instant.now().minus(7, ChronoUnit.DAYS);
            if (oldReport.get().getCreatedAt().isAfter(sevenDaysAgo)) {
                throw new AppException(ErrorCode.INVALID_TIME_REPORT);
            }
        }
        if(type == ReportType.JOB){
            if(!jobRepository.existsById(targetId))
                throw new AppException(ErrorCode.JOB_NOT_FOUND);
        }
        else if(type == ReportType.JOB_SEEKER)
            if(!userRepository.existsById(targetId))
                throw new AppException(ErrorCode.JOB_SEEKER_NOT_FOUND);
        else
            if(!userRepository.existsById(targetId))
                throw new AppException(ErrorCode.RECRUITER_NOT_FOUND);

        Report report = Report.builder()
                .reporter(reporter)
                .type(request.getTargetType())
                .reason(request.getReason())
                .status(ReportStatus.PENDING)
                .targetId(request.getTargetId())
                .build();
        return reportMapper.toReportResponse(reportRepository.save(report));
    }

    @Override
    @PreAuthorize("hasAuthority('ADMIN')")
    public ReportDashboardResponse getReportsFiltered(ReportFilterRequest filter, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Specification<Report> baseSpec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.getType() != null) {
                predicates.add(cb.equal(root.get("type"), filter.getType()));
            }
            if (filter.getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), filter.getStatus()));
            }

            if (filter.getFromDate() != null) {
                Instant fromInstant = filter.getFromDate().atStartOfDay().toInstant(ZoneOffset.UTC);
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), fromInstant));
            }
            if (filter.getToDate() != null) {
                Instant toInstant = filter.getToDate().plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);
                predicates.add(cb.lessThan(root.get("createdAt"), toInstant));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        // Now handle keyword: could be an email (contains @) or a reason search
        Specification<Report> keywordSpec = null;
        if (filter.getKeyword() != null && !filter.getKeyword().isBlank()) {
            String keyword = filter.getKeyword().trim();
            if (keyword.contains("@")) {
                // treat as email search: find matching users first, then filter by reporterId in (...)
                List<UUID> matchedUserIds = userRepository.findAllByEmailContainingIgnoreCase(keyword)
                        .stream()
                        .map(User::getId)
                        .toList();

                // if no user match => no results at all
                if (matchedUserIds.isEmpty()) {
                    // return empty page + zero counts
                    PageResponse<ReportResponse> emptyPage = PageResponse.<ReportResponse>builder()
                            .items(Collections.emptyList())
                            .page(0)
                            .size(size)
                            .totalElements(0)
                            .totalPages(0)
                            .build();
                    return ReportDashboardResponse.builder()
                            .page(emptyPage)
                            .pending(0)
                            .resolved(0)
                            .dismiss(0)
                            .build();
                }

                keywordSpec = (root, query, cb) -> root.get("reporter").get("id").in(matchedUserIds);
            } else {
                // treat as reason search (case-insensitive)
                keywordSpec = (root, query, cb) -> {
                    String pattern = "%" + keyword.toLowerCase() + "%";
                    return cb.like(cb.lower(root.get("reason")), pattern);
                };
            }
        }

        // Combine baseSpec and keywordSpec
        Specification<Report> finalSpec = (keywordSpec == null) ? baseSpec : baseSpec.and(keywordSpec);

        // 1) get ALL matching (for dashboard counts)
        List<Report> allMatching = reportRepository.findAll(finalSpec);

        long pendingCount = allMatching.stream().filter(r -> r.getStatus() == ReportStatus.PENDING).count();
        long resolvedCount = allMatching.stream().filter(r -> r.getStatus() == ReportStatus.RESOLVED).count();
        long dismissedCount = allMatching.stream().filter(r -> r.getStatus() == ReportStatus.DISMISSED).count();

        // 2) get paged results for FE table
        Page<Report> pageResult = reportRepository.findAll(finalSpec, pageable);

        List<ReportResponse> items = pageResult.getContent()
                .stream()
                .map(reportMapper::toReportResponse)
                .toList();

        PageResponse<ReportResponse> pageResponse = PageResponse.<ReportResponse>builder()
                .items(items)
                .page(pageResult.getNumber())
                .size(pageResult.getSize())
                .totalElements(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .build();

        return ReportDashboardResponse.builder()
                .page(pageResponse)
                .pending(pendingCount)
                .resolved(resolvedCount)
                .dismiss(dismissedCount)
                .build();
    }


    @Override
    @PreAuthorize("hasAuthority('ADMIN')")
    public ReportResponse setReportStatus(UUID reportId, ReportStatus status) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new AppException(ErrorCode.REPORT_NOT_FOUND));
        report.setStatus(status);
        return  reportMapper.toReportResponse(reportRepository.save(report));
    }
}
