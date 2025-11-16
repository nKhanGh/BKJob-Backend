package com.hcmut.bkjob.dto.response;

import com.hcmut.bkjob.dto.PageResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdminActionDashboardResponse {
    private PageResponse<UserActionResponse> page;

    private long deleteCount;
    private long updateCount;
    private long restoreCount;
}

