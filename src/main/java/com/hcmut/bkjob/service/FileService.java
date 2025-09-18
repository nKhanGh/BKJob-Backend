package com.hcmut.bkjob.service;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface FileService {
    Resource loadFile(String filename);

    String saveFile(MultipartFile file);
}
