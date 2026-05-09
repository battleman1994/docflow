package com.docflow.storage.service;

import io.minio.*;
import io.minio.http.Method;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class FileStorageService {

    private final MinioClient minioClient;
    private final String bucket;
    private final Map<String, byte[]> memoryStore = new ConcurrentHashMap<>();
    private boolean minioAvailable = false;

    public FileStorageService(
            @Autowired(required = false) MinioClient minioClient,
            @Value("${docflow.minio.bucket:docflow}") String bucket) {
        this.minioClient = minioClient;
        this.bucket = bucket;
        if (minioClient != null) {
            try {
                ensureBucket();
                minioAvailable = true;
                log.info("MinIO connected: bucket={}", bucket);
            } catch (Exception e) {
                log.warn("MinIO unavailable, using in-memory storage: {}", e.getMessage());
            }
        } else {
            log.info("MinIO not configured, using in-memory storage");
        }
    }

    private void ensureBucket() throws Exception {
        boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
        if (!exists) {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
            log.info("Created MinIO bucket: {}", bucket);
        }
    }

    public String upload(String prefix, String originalFilename, String contentType,
                         InputStream inputStream, long size) {
        try {
            byte[] data = inputStream.readAllBytes();
            return upload(prefix, originalFilename, contentType, data);
        } catch (Exception e) {
            throw new RuntimeException("Failed to read input stream", e);
        }
    }

    public String upload(String prefix, String originalFilename, String contentType, byte[] data) {
        String objectName = prefix + "/" + UUID.randomUUID() + "_" + originalFilename;

        if (minioAvailable) {
            try {
                minioClient.putObject(PutObjectArgs.builder()
                        .bucket(bucket).object(objectName)
                        .stream(new java.io.ByteArrayInputStream(data), data.length, -1)
                        .contentType(contentType).build());
                return objectName;
            } catch (Exception e) {
                log.warn("MinIO upload failed, falling back to memory: {}", e.getMessage());
                minioAvailable = false;
            }
        }

        memoryStore.put(objectName, data);
        return objectName;
    }

    public byte[] download(String objectName) {
        if (minioAvailable) {
            try (var stream = minioClient.getObject(
                    GetObjectArgs.builder().bucket(bucket).object(objectName).build())) {
                return stream.readAllBytes();
            } catch (Exception e) {
                log.warn("MinIO download failed, trying memory: {}", e.getMessage());
            }
        }

        byte[] data = memoryStore.get(objectName);
        if (data == null) {
            throw new RuntimeException("File not found: " + objectName);
        }
        return data;
    }

    public String presignedUrl(String objectName, int expiryMinutes) {
        if (minioAvailable) {
            try {
                return minioClient.getPresignedObjectUrl(
                        GetPresignedObjectUrlArgs.builder()
                                .bucket(bucket).object(objectName)
                                .method(Method.GET)
                                .expiry(expiryMinutes, TimeUnit.MINUTES).build());
            } catch (Exception e) {
                log.warn("MinIO presigned URL failed: {}", e.getMessage());
            }
        }
        return "/api/v1/documents/download?object=" + objectName;
    }

    public void delete(String objectName) {
        if (minioAvailable) {
            try {
                minioClient.removeObject(RemoveObjectArgs.builder().bucket(bucket).object(objectName).build());
                return;
            } catch (Exception e) {
                log.warn("MinIO delete failed, removing from memory: {}", e.getMessage());
            }
        }
        memoryStore.remove(objectName);
    }
}
