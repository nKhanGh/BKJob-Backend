package com.hcmut.bkjob.mapper;

import com.hcmut.bkjob.dto.response.AddressResponse;
import com.hcmut.bkjob.entity.Address;
import org.springframework.stereotype.Component;

@Component
public class AddressMapper {
    public AddressResponse toResponse(Address industry) {
        return AddressResponse.builder()
                .id(industry.getId())
                .district(industry.getDistrict())
                .province(industry.getProvince())
                .build();
    }
}
