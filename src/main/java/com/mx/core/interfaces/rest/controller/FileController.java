package com.mx.core.interfaces.rest.controller;

import java.io.InputStream;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.mx.core.application.port.in.DeleteFileUseCase;
import com.mx.core.application.port.in.DownloadFileUseCase;
import com.mx.core.application.port.in.GetFileMetadataUseCase;
import com.mx.core.application.port.in.UploadFileUseCase;
import com.mx.core.domain.model.FileMetadata;
import com.mx.core.interfaces.rest.dto.FileMetadataResponse;
import com.mx.core.interfaces.rest.dto.FileUploadResponse;
import com.mx.core.interfaces.rest.mapper.FileRestMapper;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Controlador REST para gestión de archivos.
 * Endpoints para upload, download y gestión de archivos.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
@Tag(name = "Files", description = "File upload/download management")
@SecurityRequirement(name = "bearerAuth")
public class FileController {
    
    private final UploadFileUseCase uploadFileUseCase;
    private final DownloadFileUseCase downloadFileUseCase;
    private final DeleteFileUseCase deleteFileUseCase;
    private final GetFileMetadataUseCase getFileMetadataUseCase;
    private final FileRestMapper mapper;
    
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a file", description = "Uploads a file to the storage system")
    public ResponseEntity<FileUploadResponse> uploadFile(
        @RequestParam("file") MultipartFile file,
        @RequestParam(value = "category", defaultValue = "general") String category,
        @RequestParam(value = "publicAccess", defaultValue = "false") boolean publicAccess
    ) {
        try {
            UUID userId = getCurrentUserId();
            
            FileMetadata metadata = uploadFileUseCase.uploadFile(
                file.getInputStream(),
                file.getOriginalFilename(),
                file.getContentType(),
                file.getSize(),
                category,
                userId,
                publicAccess
            );
            
            FileUploadResponse response = mapper.toUploadResponse(metadata);
            // TODO: Set public URL if needed
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error uploading file", e);
            throw new RuntimeException("Failed to upload file", e);
        }
    }
    
    @GetMapping("/{fileId}/download")
    @Operation(summary = "Download a file", description = "Downloads a file by its ID")
    public ResponseEntity<InputStreamResource> downloadFile(
        @Parameter(description = "File ID") @PathVariable UUID fileId
    ) {
        UUID userId = getCurrentUserId();
        
        FileMetadata metadata = getFileMetadataUseCase.getFileMetadata(fileId);
        InputStream fileStream = downloadFileUseCase.downloadFile(fileId, userId);
        
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + metadata.getOriginalFilename() + "\"")
            .contentType(MediaType.parseMediaType(metadata.getContentType()))
            .contentLength(metadata.getFileSize())
            .body(new InputStreamResource(fileStream));
    }
    
    @GetMapping("/{fileId}")
    @Operation(summary = "Get file metadata", description = "Retrieves metadata of a file by its ID")
    public ResponseEntity<FileMetadataResponse> getFileMetadata(
        @Parameter(description = "File ID") @PathVariable UUID fileId
    ) {
        FileMetadata metadata = getFileMetadataUseCase.getFileMetadata(fileId);
        FileMetadataResponse response = mapper.toMetadataResponse(metadata);
        // TODO: Set public URL if needed
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/user/{userId}")
    @Operation(summary = "Get user files", description = "Lists all files uploaded by a user")
    public ResponseEntity<List<FileMetadataResponse>> getUserFiles(
        @Parameter(description = "User ID") @PathVariable UUID userId,
        @RequestParam(required = false) String category
    ) {
        List<FileMetadata> files = getFileMetadataUseCase.getUserFiles(userId, category);
        List<FileMetadataResponse> response = files.stream()
            .map(mapper::toMetadataResponse)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/category/{category}")
    @Operation(summary = "Get files by category", description = "Lists all files in a category")
    public ResponseEntity<List<FileMetadataResponse>> getFilesByCategory(
        @Parameter(description = "File category") @PathVariable String category
    ) {
        List<FileMetadata> files = getFileMetadataUseCase.getFilesByCategory(category);
        List<FileMetadataResponse> response = files.stream()
            .map(mapper::toMetadataResponse)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{fileId}")
    @Operation(summary = "Delete a file", description = "Soft deletes a file (marks as deleted)")
    public ResponseEntity<Void> deleteFile(
        @Parameter(description = "File ID") @PathVariable UUID fileId
    ) {
        UUID userId = getCurrentUserId();
        deleteFileUseCase.deleteFile(fileId, userId);
        return ResponseEntity.noContent().build();
    }
    
    @DeleteMapping("/{fileId}/permanent")
    @Operation(summary = "Permanently delete a file", 
               description = "Permanently deletes a file from storage and database (admin only)")
    public ResponseEntity<Void> permanentlyDeleteFile(
        @Parameter(description = "File ID") @PathVariable UUID fileId
    ) {
        // TODO: Add admin role check
        deleteFileUseCase.permanentlyDeleteFile(fileId);
        return ResponseEntity.noContent().build();
    }
    
    private UUID getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("User not authenticated");
        }
        return UUID.fromString(authentication.getName());
    }
}
