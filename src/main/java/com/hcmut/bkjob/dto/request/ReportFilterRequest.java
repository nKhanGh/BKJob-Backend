package com.hcmut.bkjob.dto.request;

import com.hcmut.bkjob.enums.ReportStatus;
import com.hcmut.bkjob.enums.ReportType;
import jakarta.annotation.Nullable;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
public class ReportFilterRequest {
    @Nullable
    private ReportType type;
    @Nullable
    private ReportStatus status;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fromDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate toDate;

    String keyword;
}
