package com.hcmut.bkjob.mapper;

import com.hcmut.bkjob.dto.request.RecruiterUpdateRequest;
import com.hcmut.bkjob.dto.response.RecruiterResponse;
import com.hcmut.bkjob.entity.Recruiter;
import org.springframework.stereotype.Component;

@Component
public class RecruiterMapper {

    public RecruiterResponse toResponse(Recruiter recruiter) {
        if (recruiter == null) return null;
        return RecruiterResponse.builder()
                .userId(recruiter.getUserId())
                .name(recruiter.getName())
                .address(recruiter.getAddress())
                .description(recruiter.getDescription())
                .build();
    }

    public void updateRecruiter(RecruiterUpdateRequest request,Recruiter recruiter){
        if (recruiter == null || request == null) return;
        if(request.getName() != null)
            recruiter.setName(request.getName());
        if(request.getAddress() != null)
            recruiter.setAddress(request.getAddress());
        if(request.getDescription() != null)
            recruiter.setDescription(request.getDescription());
    }
}