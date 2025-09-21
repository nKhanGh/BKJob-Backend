package com.hcmut.bkjob.service;

import com.hcmut.bkjob.enums.FolderName;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface S3Service {
    String uploadFile(MultipartFile file, FolderName folderName) throws IOException;
    void deleteFile(String fileUrl);
}
