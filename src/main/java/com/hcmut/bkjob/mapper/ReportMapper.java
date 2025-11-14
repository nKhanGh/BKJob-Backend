package com.hcmut.bkjob.mapper;

import com.hcmut.bkjob.dto.response.ReportResponse;
import com.hcmut.bkjob.entity.AdminAction;
import com.hcmut.bkjob.entity.Report;
import com.hcmut.bkjob.enums.ReportType;
import com.hcmut.bkjob.service.JobService;
import com.hcmut.bkjob.service.UserService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ReportMapper {
    UserMapper userMapper;
    UserService userService;
    JobService jobService;

    public ReportResponse toReportResponse(Report report) {
        return ReportResponse.builder()
                .id(report.getId())
                .reporter(userMapper.toResponse(report.getReporter()))
                .reason(report.getReason())
                .status(report.getStatus())
                .target(report.getType() == ReportType.JOB
                        ? jobService.getJobById(report.getTargetId())
                        : userService.getUserById(report.getTargetId())
                )
                .type(report.getType())
                .createdAt(report.getCreatedAt())
                .build();
    }
}
