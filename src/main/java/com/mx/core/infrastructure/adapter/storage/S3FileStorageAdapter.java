package com.mx.core.infrastructure.adapter.storage;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.mx.core.application.port.out.FileStoragePort;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

/**
 * Adaptador de almacenamiento en Amazon S3.
 * Implementa FileStoragePort para guardar archivos en S3.
 * 
 * Para habilitar este adaptador:
 * - Configurar storage.type=s3 en application.yml
 * - Configurar credenciales AWS
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "storage.type", havingValue = "s3")
@RequiredArgsConstructor
public class S3FileStorageAdapter implements FileStoragePort {
    
    @Value("${storage.s3.bucket}")
    private String bucketName;
    
    @Value("${storage.s3.region:us-east-1}")
    private String region;
    
    @Value("${storage.s3.access-key}")
    private String accessKey;
    
    @Value("${storage.s3.secret-key}")
    private String secretKey;
    
    private S3Client s3Client;
    
    @PostConstruct
    public void init() {
        AwsBasicCredentials credentials = AwsBasicCredentials.create(accessKey, secretKey);
        
        this.s3Client = S3Client.builder()
            .region(software.amazon.awssdk.regions.Region.of(region))
            .credentialsProvider(StaticCredentialsProvider.create(credentials))
            .build();
        
        log.info("S3 storage adapter initialized for bucket: {} in region: {}", bucketName, region);
    }
    
    @Override
    public String store(InputStream inputStream, String storagePath, String contentType) {
        try {
            byte[] fileBytes = inputStream.readAllBytes();
            
            PutObjectRequest putRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(storagePath)
                .contentType(contentType)
                .build();
            
            s3Client.putObject(putRequest, software.amazon.awssdk.core.sync.RequestBody.fromBytes(fileBytes));
            
            log.info("File stored successfully in S3: {}/{}", bucketName, storagePath);
            return storagePath;
            
        } catch (IOException e) {
            log.error("Error storing file in S3: {}", storagePath, e);
            throw new RuntimeException("Failed to store file in S3", e);
        }
    }
    
    @Override
    public InputStream retrieve(String storagePath) {
        try {
            GetObjectRequest getRequest = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(storagePath)
                .build();
            
            byte[] fileBytes = s3Client.getObjectAsBytes(getRequest).asByteArray();
            return new ByteArrayInputStream(fileBytes);
            
        } catch (NoSuchKeyException e) {
            log.error("File not found in S3: {}", storagePath);
            throw new RuntimeException("File not found in S3: " + storagePath, e);
        } catch (Exception e) {
            log.error("Error retrieving file from S3: {}", storagePath, e);
            throw new RuntimeException("Failed to retrieve file from S3", e);
        }
    }
    
    @Override
    public void delete(String storagePath) {
        try {
            DeleteObjectRequest deleteRequest = DeleteObjectRequest.builder()
                .bucket(bucketName)
                .key(storagePath)
                .build();
            
            s3Client.deleteObject(deleteRequest);
            log.info("File deleted from S3: {}/{}", bucketName, storagePath);
            
        } catch (Exception e) {
            log.error("Error deleting file from S3: {}", storagePath, e);
            throw new RuntimeException("Failed to delete file from S3", e);
        }
    }
    
    @Override
    public boolean exists(String storagePath) {
        try {
            HeadObjectRequest headRequest = HeadObjectRequest.builder()
                .bucket(bucketName)
                .key(storagePath)
                .build();
            
            s3Client.headObject(headRequest);
            return true;
            
        } catch (NoSuchKeyException e) {
            return false;
        } catch (Exception e) {
            log.error("Error checking file existence in S3: {}", storagePath, e);
            return false;
        }
    }
    
    @Override
    public String getPublicUrl(String storagePath) {
        // Generar URL pública (requiere que el bucket tenga política pública)
        return String.format("https://%s.s3.%s.amazonaws.com/%s", 
            bucketName, region, storagePath);
    }
    
    /**
     * Genera una URL pre-firmada para acceso temporal.
     * 
     * @param storagePath Ruta del archivo en S3
     * @param durationMinutes Duración de validez en minutos
     * @return URL pre-firmada
     */
    public String getPresignedUrl(String storagePath, int durationMinutes) {
        // Implementación de URL pre-firmada
        // Requiere software.amazon.awssdk:s3-presigner
        log.warn("Presigned URL generation not implemented yet");
        return getPublicUrl(storagePath);
    }
}
