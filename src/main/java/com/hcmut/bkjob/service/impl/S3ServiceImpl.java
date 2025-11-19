package com.hcmut.bkjob.service.impl;

import com.hcmut.bkjob.enums.FolderName;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.service.S3Service;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.ObjectCannedACL;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class S3ServiceImpl implements S3Service {

    S3Client s3Client;

    @NonFinal
    @Value("${cloud.aws.bucket.name}")
    String bucketName;

    @NonFinal
    @Value("${cloud.aws.baseUrl}")
    String baseUrl;

    @Override
    public String uploadFile(MultipartFile file, FolderName folderName) throws IOException {
        String originalFilename = file.getOriginalFilename();
        if(originalFilename == null){
            throw new AppException(ErrorCode.FILE_NOT_FOUND);
        }
        String contentType = file.getContentType();
        if (contentType == null) {
            contentType = "application/octet-stream";
        }

        String fileName = folderName.toString() + "/" +  System.currentTimeMillis() + "_" +
                originalFilename.replaceAll("[^a-zA-Z0-9._-]", "_");
        s3Client.putObject(PutObjectRequest.builder()
                        .bucket(bucketName)
                        .acl(ObjectCannedACL.PUBLIC_READ)
                        .key(fileName)
                        .contentType(contentType)
                .build(),
                RequestBody.fromBytes(file.getBytes())
        );
        return baseUrl + fileName;
    }

    @Override
    public void deleteFile(String fileUrl) {
        if(fileUrl == null || fileUrl.isEmpty()){
            throw new AppException(ErrorCode.FILE_NOT_FOUND);
        }
        String fileName = fileUrl.replace(baseUrl, "");
        log.info(fileName);
        if(fileName.equals("bkjobImage/default_avatar.jpg"))
            return;
        if(fileName.equals("bkjobImage/default_company.png"))
            return;
        if(!fileName.startsWith("bkjobImage/")){
            return;
        }
        s3Client.deleteObject(DeleteObjectRequest.builder()
                .key(fileName)
                .bucket(bucketName)
                .build()
        );
    }
}
