package com.hcmut.bkjob.controller;

import com.hcmut.bkjob.service.FileService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.file.Files;

@RestController
@RequestMapping("/files")
public class FileController {

    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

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
}