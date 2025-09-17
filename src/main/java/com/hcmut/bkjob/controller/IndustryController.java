package com.hcmut.bkjob.controller;

import com.hcmut.bkjob.dto.request.IndustryRequest;
import com.hcmut.bkjob.dto.response.IndustryResponse;
import com.hcmut.bkjob.service.IndustryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/industries")
@RequiredArgsConstructor
public class IndustryController {

    private final IndustryService industryService;

    @GetMapping
    public ResponseEntity<List<IndustryResponse>> getAllIndustries() {
        return ResponseEntity.ok(industryService.getAllIndustries());
    }

    @PostMapping
    public ResponseEntity<IndustryResponse> createIndustry(@RequestBody IndustryRequest request) {
        return ResponseEntity.ok(industryService.createIndustry(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<IndustryResponse> updateIndustry(
            @PathVariable UUID id,
            @RequestBody IndustryRequest request) {
        return ResponseEntity.ok(industryService.updateIndustry(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteIndustry(@PathVariable UUID id) {
        industryService.deleteIndustry(id);
        return ResponseEntity.ok().build();
    }
}