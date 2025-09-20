package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.FileUploadResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface S3Service {
    FileUploadResponse uploadFile(MultipartFile file) throws IOException;
    void deleteFile(String fileName);
}
