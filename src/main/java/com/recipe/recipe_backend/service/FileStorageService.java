package com.recipe.recipe_backend.service;

import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileStorageService {

    private final MinioClient minioClient;

    @Value("${spring.minio.bucket-name}")
    private String bucketName;

    @Value("${spring.minio.endpoint}")
    private String endpoint;

    @Value("${spring.minio.public-endpoint:}")
    private String publicEndpoint;

    /**
     * 上传文件并返回访问URL
     */
    public String uploadFile(MultipartFile file) {
        try{
            //检查存储桶是否存在，不存在则创建
            boolean isPresent = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
            if (!isPresent) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
            }
            //生成唯一文件名
            String originalFileName = file.getOriginalFilename();
            String extension = originalFileName.substring(originalFileName.lastIndexOf("."));
            String fileName = UUID.randomUUID().toString() + extension;
            //上传文件
            InputStream inputStream = file.getInputStream();
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(fileName)
                            .stream(inputStream,file.getSize(),-1)
                            .contentType(file.getContentType())
                            .build()
            );
            return (publicEndpoint.isEmpty() ? endpoint : publicEndpoint) + "/" + bucketName + "/" + fileName;
        }catch (Exception e){
            throw new RuntimeException("文件上传失败" + e.getMessage());
        }
    }

}
