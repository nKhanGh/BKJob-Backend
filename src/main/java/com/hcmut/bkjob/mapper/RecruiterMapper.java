package com.hcmut.bkjob.mapper;

import com.hcmut.bkjob.dto.request.RecruiterUpdateRequest;
import com.hcmut.bkjob.dto.response.RecruiterResponse;
import com.hcmut.bkjob.entity.Address;
import com.hcmut.bkjob.entity.Recruiter;
import com.hcmut.bkjob.repository.ApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RecruiterMapper {
    private final AddressMapper addressMapper;
    private final ApplicationRepository applicationRepository;
    private final IndustryMapper industryMapper;

    public RecruiterResponse toResponse(Recruiter recruiter) {
        if (recruiter == null) return null;
        return RecruiterResponse.builder()
                .userId(recruiter.getUserId())
                .companyName(recruiter.getCompanyName())
                .address(addressMapper.toResponse(recruiter.getAddress()))
                .description(recruiter.getDescription())
                .employeesSize(recruiter.getEmployeesSize())
                .industries(recruiter.getIndustries().stream().map(industryMapper::toResponse).toList())
                .applicationCount(applicationRepository.countByRecruiter(recruiter.getUserId()))
                .build();
    }

    public void updateRecruiter(RecruiterUpdateRequest request, Recruiter recruiter, Address address){
        if (recruiter == null || request == null) return;
        if(request.getCompanyName() != null)
            recruiter.setCompanyName(request.getCompanyName());
        if(address != null)
            recruiter.setAddress(address);
        if(request.getDescription() != null)
            recruiter.setDescription(request.getDescription());
    }
}