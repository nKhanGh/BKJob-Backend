package com.hcmut.bkjob.controller;

import com.hcmut.bkjob.dto.ApiResponse;
import com.hcmut.bkjob.dto.FileUploadResponse;
import com.hcmut.bkjob.service.FileService;
import com.hcmut.bkjob.service.S3Service;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;

@RestController
@RequestMapping("/files")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FileController {

    FileService fileService;
    S3Service s3Service;

    // API để xem file
    @GetMapping("/cv/{filename:.+}")
    public ResponseEntity<Resource> getCvFile(@PathVariable String filename) throws IOException {
        Resource file = fileService.loadFile(filename);

        String contentType = Files.probeContentType(file.getFile().toPath());

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .body(file);
    }

    // API để tải file (download)
    @GetMapping("/cv/{filename:.+}/download")
    public ResponseEntity<Resource> downloadCvFile(@PathVariable String filename) {
        Resource file = fileService.loadFile(filename);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(file);
    }

    @PostMapping("/upload")
    public ApiResponse<FileUploadResponse> uploadFile(
            @RequestParam(required = true) MultipartFile file
            ) throws IOException {
        return ApiResponse.<FileUploadResponse>builder()
                .result(s3Service.uploadFile(file))
                .message("File has been uploaded!")
                .build();
    }
}