package com.hcmut.bkjob.service.impl;

import com.hcmut.bkjob.dto.request.AddressRequest;
import com.hcmut.bkjob.dto.response.AddressResponse;
import com.hcmut.bkjob.entity.Address;
import com.hcmut.bkjob.mapper.AddressMapper;
import com.hcmut.bkjob.repository.AddressRepository;
import com.hcmut.bkjob.service.AddressService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AddressServiceImpl implements AddressService {
    AddressRepository addressRepository;
    AddressMapper addressMapper;
    @Override
    public AddressResponse createAddress(AddressRequest request) {
        Address address = Address.builder()
                .district(request.getDistrict())
                .province(request.getProvince())
                .build();
        addressRepository.save(address);
        return AddressResponse.builder()
                .id(address.getId())
                .district(address.getDistrict())
                .province(address.getProvince())
                .build();
    }

    @Override
    public List<AddressResponse> getAddresses() {
        return addressRepository.findAll().stream().map(addressMapper::toResponse).toList();
    }

    @Override
    public List<AddressResponse> createListAddresses(List<AddressRequest> requests) {
        requests.forEach(this::createAddress);
        return addressRepository.findAll().stream().map(addressMapper::toResponse).toList();
    }

    @Override
    public List<String> getProvinces() {
        return addressRepository.findAll().stream()
                .map(Address::getProvince)
                .distinct()
                .toList();
    }
}
