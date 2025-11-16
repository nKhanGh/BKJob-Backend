package com.hcmut.bkjob.dto.request;

import com.hcmut.bkjob.enums.AdminActionType;
import com.hcmut.bkjob.enums.ReportType;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
public class AdminActionFilterRequest {
    private ReportType targetType;
    private AdminActionType actionType;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fromDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate toDate;

    String keyword;
}
