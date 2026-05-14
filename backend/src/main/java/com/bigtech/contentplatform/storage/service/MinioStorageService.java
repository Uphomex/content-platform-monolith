package com.bigtech.contentplatform.storage.service;

import com.bigtech.contentplatform.common.BusinessException;
import com.bigtech.contentplatform.config.AppProperties;
import com.bigtech.contentplatform.storage.dto.FileUploadResponse;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class MinioStorageService implements StorageService {
    private final MinioClient minioClient;
    private final AppProperties appProperties;

    public MinioStorageService(MinioClient minioClient, AppProperties appProperties) {
        this.minioClient = minioClient;
        this.appProperties = appProperties;
    }

    @Override
    public FileUploadResponse upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("file is empty");
        }
        try {
            AppProperties.Minio minio = appProperties.getMinio();
            ensureBucket(minio.getBucket());
            String objectName = buildObjectName(file.getOriginalFilename());
            String contentType = file.getContentType() == null ? "application/octet-stream" : file.getContentType();
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(minio.getBucket())
                    .object(objectName)
                    .stream(file.getInputStream(), file.getSize(), -1)
                    .contentType(contentType)
                    .build());
            FileUploadResponse response = new FileUploadResponse();
            response.setObjectName(objectName);
            response.setUrl(minio.getPublicEndpoint() + "/" + minio.getBucket() + "/" + objectName);
            response.setContentType(contentType);
            response.setSize(file.getSize());
            return response;
        } catch (Exception exception) {
            throw new BusinessException("upload file failed: " + exception.getMessage());
        }
    }

    private void ensureBucket(String bucket) throws Exception {
        boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
        if (!exists) {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
        }
    }

    private String buildObjectName(String originalFilename) {
        String datePath = DateTimeFormatter.ofPattern("yyyy/MM/dd").format(LocalDate.now());
        String extension = "";
        if (originalFilename != null && originalFilename.lastIndexOf('.') >= 0) {
            extension = originalFilename.substring(originalFilename.lastIndexOf('.'));
        }
        return "content/" + datePath + "/" + UUID.randomUUID() + extension;
    }
}

