package com.library.service.impl;

import com.library.service.FileStorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Implementation of FileStorageService for local file storage.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Service
public class FileStorageServiceImpl implements FileStorageService {

    private static final Logger logger = LoggerFactory.getLogger(FileStorageServiceImpl.class);

    @Value("${library.storage.base-path:./uploads}")
    private String basePath;

    @Value("${library.storage.max-file-size:10485760}") // 10MB default
    private long maxFileSize;

    private Path rootLocation;

    @PostConstruct
    public void init() {
        try {
            rootLocation = Paths.get(basePath);
            Files.createDirectories(rootLocation);
            logger.info("File storage initialized at: {}", rootLocation.toAbsolutePath());
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize file storage", e);
        }
    }

    @Override
    public String storeFile(MultipartFile file, String directory) throws IOException {
        String filename = generateUniqueFilename(file.getOriginalFilename());
        return storeFile(file, directory, filename);
    }

    @Override
    public String storeFile(MultipartFile file, String directory, String filename) throws IOException {
        if (file.isEmpty()) {
            throw new IOException("Cannot store empty file");
        }

        if (file.getSize() > maxFileSize) {
            throw new IOException("File size exceeds maximum allowed size");
        }

        // Sanitize filename
        String cleanFilename = StringUtils.cleanPath(filename);

        if (cleanFilename.contains("..")) {
            throw new IOException("Invalid filename: " + cleanFilename);
        }

        // Create directory if not exists
        Path directoryPath = rootLocation.resolve(directory);
        Files.createDirectories(directoryPath);

        // Store file
        Path destinationFile = directoryPath.resolve(cleanFilename);
        Files.copy(file.getInputStream(), destinationFile, StandardCopyOption.REPLACE_EXISTING);

        String relativePath = directory + "/" + cleanFilename;
        logger.info("Stored file: {}", relativePath);

        return relativePath;
    }

    @Override
    public byte[] getFile(String filePath) throws IOException {
        Path file = rootLocation.resolve(filePath);
        if (!Files.exists(file)) {
            throw new IOException("File not found: " + filePath);
        }
        return Files.readAllBytes(file);
    }

    @Override
    public Path getFilePath(String filePath) {
        return rootLocation.resolve(filePath);
    }

    @Override
    public boolean deleteFile(String filePath) {
        try {
            Path file = rootLocation.resolve(filePath);
            boolean deleted = Files.deleteIfExists(file);
            if (deleted) {
                logger.info("Deleted file: {}", filePath);
            }
            return deleted;
        } catch (IOException e) {
            logger.error("Error deleting file: {}", filePath, e);
            return false;
        }
    }

    @Override
    public List<String> listFiles(String directory) {
        try (Stream<Path> paths = Files.walk(rootLocation.resolve(directory), 1)) {
            return paths
                    .filter(Files::isRegularFile)
                    .map(path -> directory + "/" + path.getFileName().toString())
                    .collect(Collectors.toList());
        } catch (IOException e) {
            logger.error("Error listing files in directory: {}", directory, e);
            return new ArrayList<>();
        }
    }

    @Override
    public boolean fileExists(String filePath) {
        return Files.exists(rootLocation.resolve(filePath));
    }

    @Override
    public String getFileUrl(String filePath) {
        return "/api/v1/files/" + filePath;
    }

    @Override
    public boolean isValidFileType(MultipartFile file, List<String> allowedTypes) {
        String contentType = file.getContentType();
        if (contentType == null) {
            return false;
        }
        return allowedTypes.stream()
                .anyMatch(type -> contentType.toLowerCase().startsWith(type.toLowerCase()));
    }

    @Override
    public long getFileSize(String filePath) {
        try {
            return Files.size(rootLocation.resolve(filePath));
        } catch (IOException e) {
            return -1;
        }
    }

    @Override
    public String generateUniqueFilename(String originalFilename) {
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        return UUID.randomUUID().toString() + extension;
    }
}
// Fix: Validate file type
