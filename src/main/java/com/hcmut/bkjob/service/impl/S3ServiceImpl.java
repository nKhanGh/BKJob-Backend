package com.hcmut.bkjob.service.impl;

import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.service.S3Service;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class S3ServiceImpl implements S3Service {

    S3Client s3Client;

    @NonFinal
    @Value("${cloud.aws.bucket.name}")
    String bucketName;

    @Override
    public void uploadFile(MultipartFile file) throws IOException {
        String originalFilename = file.getOriginalFilename();
        if(originalFilename == null){
            throw new AppException(ErrorCode.FILE_NOT_FOUND);
        }
        String fileName = System.currentTimeMillis() + "_" +
                originalFilename.replaceAll("[^a-zA-Z0-9._-]", "_");
        s3Client.putObject(PutObjectRequest.builder()
                        .bucket(bucketName)
                        .key(fileName)
                .build(),
                RequestBody.fromBytes(file.getBytes())
        );
    }

    @Override
    public byte[] downloadFile(String key) {
        return new byte[0];
    }
}
