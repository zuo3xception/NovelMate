package com.myagent.novelmate.infrastructure.storage;

import com.myagent.novelmate.infrastructure.config.MinioProperties;
import io.minio.*;
import io.minio.errors.*;
import io.minio.messages.DeleteObject;
import io.minio.messages.Item;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * MinIO 文件存储服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnBean(io.minio.MinioClient.class)
public class MinioStorageService {

    private final MinioClient minioClient;
    private final MinioProperties minioProperties;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    /**
     * 初始化存储桶
     */
    public void initializeBucket() {
        try {
            String bucketName = minioProperties.getBucketName();
            boolean exists = minioClient.bucketExists(BucketExistsArgs.builder()
                    .bucket(bucketName)
                    .build());

            if (!exists) {
                minioClient.makeBucket(MakeBucketArgs.builder()
                        .bucket(bucketName)
                        .build());
                log.info("Created MinIO bucket: {}", bucketName);
            }
        } catch (Exception e) {
            log.error("Failed to initialize MinIO bucket", e);
        }
    }

    /**
     * 上传文件
     *
     * @param file     文件
     * @param category 分类 (如: novels, backups, avatars)
     * @return 文件路径
     */
    public String uploadFile(MultipartFile file, String category) throws Exception {
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename != null && originalFilename.contains(".")
                ? originalFilename.substring(originalFilename.lastIndexOf("."))
                : "";

        String datePath = LocalDateTime.now().format(DATE_FORMATTER);
        String fileName = UUID.randomUUID().toString() + extension;
        String objectName = category + "/" + datePath + "/" + fileName;

        minioClient.putObject(PutObjectArgs.builder()
                .bucket(minioProperties.getBucketName())
                .object(objectName)
                .stream(file.getInputStream(), file.getSize(), -1)
                .contentType(file.getContentType())
                .build());

        log.info("Uploaded file to MinIO: {}", objectName);
        return objectName;
    }

    /**
     * 上传字节数据
     *
     * @param data     数据
     * @param fileName 文件名
     * @param category 分类
     * @param contentType 内容类型
     * @return 文件路径
     */
    public String uploadBytes(byte[] data, String fileName, String category, String contentType) throws Exception {
        String datePath = LocalDateTime.now().format(DATE_FORMATTER);
        String objectName = category + "/" + datePath + "/" + fileName;

        minioClient.putObject(PutObjectArgs.builder()
                .bucket(minioProperties.getBucketName())
                .object(objectName)
                .stream(new ByteArrayInputStream(data), data.length, -1)
                .contentType(contentType)
                .build());

        log.info("Uploaded bytes to MinIO: {}", objectName);
        return objectName;
    }

    /**
     * 下载文件
     *
     * @param objectName 文件路径
     * @return 文件流
     */
    public InputStream downloadFile(String objectName) throws Exception {
        return minioClient.getObject(GetObjectArgs.builder()
                .bucket(minioProperties.getBucketName())
                .object(objectName)
                .build());
    }

    /**
     * 获取文件内容为字节数组
     *
     * @param objectName 文件路径
     * @return 字节数组
     */
    public byte[] getFileBytes(String objectName) throws Exception {
        try (InputStream stream = downloadFile(objectName)) {
            return stream.readAllBytes();
        }
    }

    /**
     * 删除文件
     *
     * @param objectName 文件路径
     */
    public void deleteFile(String objectName) throws Exception {
        minioClient.removeObject(RemoveObjectArgs.builder()
                .bucket(minioProperties.getBucketName())
                .object(objectName)
                .build());
        log.info("Deleted file from MinIO: {}", objectName);
    }

    /**
     * 批量删除文件
     *
     * @param objectNames 文件路径列表
     */
    public void deleteFiles(List<String> objectNames) throws Exception {
        List<DeleteObject> objects = objectNames.stream()
                .map(DeleteObject::new)
                .toList();

        minioClient.removeObjects(RemoveObjectsArgs.builder()
                .bucket(minioProperties.getBucketName())
                .objects(objects)
                .build());

        log.info("Deleted {} files from MinIO", objectNames.size());
    }

    /**
     * 获取文件 URL (临时访问链接)
     *
     * @param objectName 文件路径
     * @param expirySeconds 过期时间 (秒)
     * @return 访问 URL
     */
    public String getFileUrl(String objectName, int expirySeconds) throws Exception {
        return minioClient.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                .bucket(minioProperties.getBucketName())
                .object(objectName)
                .expiry(expirySeconds)
                .build());
    }

    /**
     * 获取文件 URL (默认7天过期)
     *
     * @param objectName 文件路径
     * @return 访问 URL
     */
    public String getFileUrl(String objectName) throws Exception {
        return getFileUrl(objectName, 7 * 24 * 3600);
    }

    /**
     * 检查文件是否存在
     *
     * @param objectName 文件路径
     * @return 是否存在
     */
    public boolean fileExists(String objectName) {
        try {
            minioClient.statObject(StatObjectArgs.builder()
                    .bucket(minioProperties.getBucketName())
                    .object(objectName)
                    .build());
            return true;
        } catch (ErrorResponseException e) {
            if ("NoSuchKey".equals(e.errorResponse().code())) {
                return false;
            }
            throw new RuntimeException("Failed to check file existence", e);
        } catch (Exception e) {
            throw new RuntimeException("Failed to check file existence", e);
        }
    }

    /**
     * 获取文件信息
     *
     * @param objectName 文件路径
     * @return 文件信息
     */
    public FileInfo getFileInfo(String objectName) throws Exception {
        StatObjectResponse stat = minioClient.statObject(StatObjectArgs.builder()
                .bucket(minioProperties.getBucketName())
                .object(objectName)
                .build());

        return new FileInfo(
                objectName,
                stat.size(),
                stat.contentType(),
                stat.lastModified() != null ? stat.lastModified().toLocalDateTime() : null
        );
    }

    /**
     * 列出分类下的所有文件
     *
     * @param category 分类
     * @return 文件列表
     */
    public List<FileInfo> listFiles(String category) throws Exception {
        List<FileInfo> files = new ArrayList<>();

        Iterable<Result<Item>> results = minioClient.listObjects(ListObjectsArgs.builder()
                .bucket(minioProperties.getBucketName())
                .prefix(category + "/")
                .recursive(true)
                .build());

        for (Result<Item> result : results) {
            Item item = result.get();
            files.add(new FileInfo(
                    item.objectName(),
                    item.size(),
                    null,
                    item.lastModified() != null ? item.lastModified().toLocalDateTime() : null
            ));
        }

        return files;
    }

    /**
     * 复制文件
     *
     * @param sourceObjectName 源文件路径
     * @param targetObjectName 目标文件路径
     */
    public void copyFile(String sourceObjectName, String targetObjectName) throws Exception {
        minioClient.copyObject(CopyObjectArgs.builder()
                .bucket(minioProperties.getBucketName())
                .object(targetObjectName)
                .source(CopySource.builder()
                        .bucket(minioProperties.getBucketName())
                        .object(sourceObjectName)
                        .build())
                .build());
        log.info("Copied file from {} to {}", sourceObjectName, targetObjectName);
    }

    /**
     * 文件信息
     */
    public record FileInfo(
            String objectName,
            long size,
            String contentType,
            LocalDateTime lastModified
    ) {}
}