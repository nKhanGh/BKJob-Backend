package com.hcmut.bkjob.service.impl;

import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.request.AdminActionFilterRequest;
import com.hcmut.bkjob.dto.request.AdminActionRequest;
import com.hcmut.bkjob.dto.response.AdminActionResponse;
import com.hcmut.bkjob.entity.AdminAction;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.mapper.AdminActionMapper;
import com.hcmut.bkjob.repository.AdminActionRepository;
import com.hcmut.bkjob.repository.UserRepository;
import com.hcmut.bkjob.service.AdminActionService;
import com.hcmut.bkjob.service.UserService;
import jakarta.persistence.criteria.Predicate;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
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
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AdminActionServiceImpl implements AdminActionService {
    AdminActionRepository adminActionRepository;
    AdminActionMapper adminActionMapper;
    UserRepository userRepository;

    @Override
    @PreAuthorize("hasAuthority('ADMIN')")
    public AdminActionResponse create(AdminActionRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        AdminAction adminAction = AdminAction.builder()
                .admin(userRepository.findByEmail(email).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND)))
                .reason(request.getReason())
                .targetId(request.getTargetId())
                .targetType(request.getTargetType())
                .actionType(request.getActionType())
                .build();
        return adminActionMapper.toResponse(adminActionRepository.save(adminAction));
    }

    @Override
    @PreAuthorize("hasAuthority('ADMIN')")
    public AdminActionResponse getById(UUID id) {
        AdminAction adminAction = adminActionRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.ADMIN_ACTION_NOT_FOUND));
        return  adminActionMapper.toResponse(adminAction);
    }

    @Override
    @PreAuthorize("hasAuthority('ADMIN')")
    public List<AdminActionResponse> getAll() {
        return adminActionRepository.findAll().stream().map(adminActionMapper::toResponse).toList();
    }


    @Override
    @PreAuthorize("hasAuthority('ADMIN')")
    public PageResponse<AdminActionResponse> getAdminActionsFiltered(AdminActionFilterRequest filter, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Specification<AdminAction> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.getTargetType() != null) {
                predicates.add(cb.equal(root.get("targetType"), filter.getTargetType()));
            }

            if (filter.getActionType() != null) {
                predicates.add(cb.equal(root.get("actionType"), filter.getActionType()));
            }

            if (filter.getFromDate() != null) {
                Instant from = filter.getFromDate().atStartOfDay().toInstant(ZoneOffset.UTC);
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), from));
            }

            if (filter.getToDate() != null) {
                Instant to = filter.getToDate().plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);
                predicates.add(cb.lessThan(root.get("createdAt"), to));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<AdminAction> pageResult = adminActionRepository.findAll(spec, pageable);


        List<AdminActionResponse> items = pageResult.getContent()
                .stream()
                .map(adminActionMapper::toResponse)
                .toList();

        return PageResponse.<AdminActionResponse>builder()
                .items(items)
                .page(pageResult.getNumber())
                .size(pageResult.getSize())
                .totalElements(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .build();
    }
}
