package com.hcmut.bkjob.service;


import com.hcmut.bkjob.dto.request.AddressRequest;
import com.hcmut.bkjob.dto.response.AddressResponse;

import java.util.List;

public interface AddressService {
    AddressResponse createAddress(AddressRequest request);
    List<AddressResponse> getAddresses();
    List<AddressResponse> createListAddresses(List<AddressRequest> requests);

    List<String> getProvinces();
}
