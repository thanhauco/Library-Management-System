package com.library.controller;

import com.library.service.FileStorageService;
import io.swagger.annotations.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for file operations.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@RestController
@RequestMapping("/api/v1/files")
@Api(tags = "Files")
public class FileController {

    private static final Logger logger = LoggerFactory.getLogger(FileController.class);
    
    private static final List<String> ALLOWED_IMAGE_TYPES = Arrays.asList(
            "image/jpeg", "image/png", "image/gif", "image/webp"
    );
    
    private static final List<String> ALLOWED_DOCUMENT_TYPES = Arrays.asList(
            "application/pdf", "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    );

    private final FileStorageService fileStorageService;

    public FileController(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }

    @PostMapping("/upload/book-cover/{bookId}")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Upload book cover image")
    public ResponseEntity<Map<String, Object>> uploadBookCover(
            @PathVariable Long bookId,
            @RequestParam("file") MultipartFile file) throws IOException {
        
        logger.info("Uploading book cover for book: {}", bookId);
        
        if (!fileStorageService.isValidFileType(file, ALLOWED_IMAGE_TYPES)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid file type"));
        }
        
        String filePath = fileStorageService.storeFile(file, "book-covers");
        
        Map<String, Object> response = new HashMap<>();
        response.put("filePath", filePath);
        response.put("fileUrl", fileStorageService.getFileUrl(filePath));
        response.put("originalName", file.getOriginalFilename());
        response.put("size", file.getSize());
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/upload/user-avatar/{userId}")
    @PreAuthorize("hasAnyRole('MEMBER', 'LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Upload user avatar")
    public ResponseEntity<Map<String, Object>> uploadUserAvatar(
            @PathVariable Long userId,
            @RequestParam("file") MultipartFile file) throws IOException {
        
        logger.info("Uploading avatar for user: {}", userId);
        
        if (!fileStorageService.isValidFileType(file, ALLOWED_IMAGE_TYPES)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid file type"));
        }
        
        String filePath = fileStorageService.storeFile(file, "user-avatars");
        
        Map<String, Object> response = new HashMap<>();
        response.put("filePath", filePath);
        response.put("fileUrl", fileStorageService.getFileUrl(filePath));
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/upload/document")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "Upload document")
    public ResponseEntity<Map<String, Object>> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam(defaultValue = "documents") String category) throws IOException {
        
        logger.info("Uploading document: {}", file.getOriginalFilename());
        
        List<String> allAllowedTypes = new java.util.ArrayList<>(ALLOWED_IMAGE_TYPES);
        allAllowedTypes.addAll(ALLOWED_DOCUMENT_TYPES);
        
        if (!fileStorageService.isValidFileType(file, allAllowedTypes)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid file type"));
        }
        
        String filePath = fileStorageService.storeFile(file, category);
        
        Map<String, Object> response = new HashMap<>();
        response.put("filePath", filePath);
        response.put("fileUrl", fileStorageService.getFileUrl(filePath));
        response.put("originalName", file.getOriginalFilename());
        response.put("size", file.getSize());
        response.put("contentType", file.getContentType());
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{*filePath}")
    @ApiOperation(value = "Download file")
    public ResponseEntity<Resource> downloadFile(@PathVariable String filePath) throws IOException {
        logger.debug("Downloading file: {}", filePath);
        
        if (!fileStorageService.fileExists(filePath)) {
            return ResponseEntity.notFound().build();
        }
        
        byte[] fileData = fileStorageService.getFile(filePath);
        ByteArrayResource resource = new ByteArrayResource(fileData);
        
        String filename = filePath.substring(filePath.lastIndexOf("/") + 1);
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentLength(fileData.length)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    @DeleteMapping("/{*filePath}")
    @PreAuthorize("hasRole('ADMIN')")
    @ApiOperation(value = "Delete file")
    public ResponseEntity<Map<String, Object>> deleteFile(@PathVariable String filePath) {
        logger.info("Deleting file: {}", filePath);
        
        boolean deleted = fileStorageService.deleteFile(filePath);
        
        Map<String, Object> response = new HashMap<>();
        response.put("deleted", deleted);
        response.put("filePath", filePath);
        
        return deleted ? ResponseEntity.ok(response) : ResponseEntity.notFound().build();
    }

    @GetMapping("/list/{directory}")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    @ApiOperation(value = "List files in directory")
    public ResponseEntity<List<String>> listFiles(@PathVariable String directory) {
        List<String> files = fileStorageService.listFiles(directory);
        return ResponseEntity.ok(files);
    }
}
// Fix: Check file size limit
