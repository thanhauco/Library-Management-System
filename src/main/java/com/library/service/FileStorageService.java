package com.library.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * Service interface for file storage operations.
 * 
 * Handles file uploads, downloads, and management for book covers,
 * user avatars, and document attachments.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
public interface FileStorageService {

    /**
     * Stores a file and returns the file path.
     */
    String storeFile(MultipartFile file, String directory) throws IOException;

    /**
     * Stores a file with a custom filename.
     */
    String storeFile(MultipartFile file, String directory, String filename) throws IOException;

    /**
     * Retrieves a file as bytes.
     */
    byte[] getFile(String filePath) throws IOException;

    /**
     * Gets the full path to a stored file.
     */
    Path getFilePath(String filePath);

    /**
     * Deletes a file.
     */
    boolean deleteFile(String filePath);

    /**
     * Lists files in a directory.
     */
    List<String> listFiles(String directory);

    /**
     * Checks if a file exists.
     */
    boolean fileExists(String filePath);

    /**
     * Gets the file URL for serving.
     */
    String getFileUrl(String filePath);

    /**
     * Validates file type against allowed types.
     */
    boolean isValidFileType(MultipartFile file, List<String> allowedTypes);

    /**
     * Gets file size in bytes.
     */
    long getFileSize(String filePath);

    /**
     * Generates a unique filename.
     */
    String generateUniqueFilename(String originalFilename);
}
