package com.hcmut.bkjob.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface S3Service {
    void uploadFile(MultipartFile file) throws IOException;
    byte[] downloadFile(String key);
}
