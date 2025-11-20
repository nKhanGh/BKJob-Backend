package com.hcmut.bkjob.controller;

import com.hcmut.bkjob.dto.ApiResponse;
import com.hcmut.bkjob.dto.request.AddressRequest;
import com.hcmut.bkjob.dto.response.AddressResponse;
import com.hcmut.bkjob.service.AddressService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/addresses")
public class AddressController {
    AddressService addressService;

    @PostMapping("/createList")
    ApiResponse<List<AddressResponse>> createList(@RequestBody List<AddressRequest> requests) {
        return ApiResponse.<List<AddressResponse>>builder()
                .result(addressService.createListAddresses(requests)).build();
    }

    @GetMapping
    ApiResponse<List<AddressResponse>> getAddresses() {
        return ApiResponse.<List<AddressResponse>>builder()
                .result(addressService.getAddresses()).build();
    }

    @GetMapping("/provinces")
    ApiResponse<List<String>> getProvinces() {
        return ApiResponse.<List<String>>builder()
                .result(addressService.getProvinces()).build();
    }
}
