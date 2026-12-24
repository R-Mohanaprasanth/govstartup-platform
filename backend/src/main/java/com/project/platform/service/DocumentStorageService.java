package com.project.platform.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class DocumentStorageService {

    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024;

    private final Path storageDirectory;

    public DocumentStorageService(
            @Value("${app.documents.storage-dir:${user.home}/innovation-platform-private-documents}")
            String storageDirectory) {

        this.storageDirectory = Path.of(storageDirectory)
                .toAbsolutePath()
                .normalize();
    }

    public StoredDocument store(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select a document to upload.");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("Document size must not exceed 5 MB.");
        }

        String originalName = sanitizeFileName(file.getOriginalFilename());
        String extension = getExtension(originalName);

        byte[] content;

        try {
            content = file.getBytes();
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to read the uploaded document.");
        }

        String detectedContentType = validateFileSignature(content, extension);

        String storageKey = UUID.randomUUID() + "." + extension;
        Path destination = resolveStoragePath(storageKey);

        try {
            Files.createDirectories(storageDirectory);

            Files.copy(
                    new java.io.ByteArrayInputStream(content),
                    destination
            );

        } catch (IOException exception) {
            throw new IllegalStateException("Unable to store the uploaded document.");
        }

        return new StoredDocument(
                storageKey,
                originalName,
                detectedContentType,
                content.length
        );
    }

    public Path resolveStoragePath(String storageKey) {

        if (storageKey == null ||
                !storageKey.matches(
                        "[0-9a-fA-F-]{36}\\.(pdf|jpg|png)")) {
            throw new IllegalArgumentException("Invalid document storage reference.");
        }

        Path resolvedPath = storageDirectory.resolve(storageKey)
                .normalize();

        if (!resolvedPath.startsWith(storageDirectory)) {
            throw new IllegalArgumentException("Invalid document storage reference.");
        }

        return resolvedPath;
    }

    public void delete(String storageKey) {

        if (storageKey == null || storageKey.isBlank()) {
            return;
        }

        try {
            Files.deleteIfExists(resolveStoragePath(storageKey));
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to delete the stored document.");
        }
    }

    private String sanitizeFileName(String originalName) {

        if (originalName == null || originalName.isBlank()) {
            throw new IllegalArgumentException("Document filename is required.");
        }

        String fileName = originalName.replace("\\", "/");
        fileName = fileName.substring(fileName.lastIndexOf('/') + 1);
        fileName = fileName.replaceAll("[\\p{Cntrl}]", "").trim();

        if (fileName.isBlank() || fileName.length() > 255) {
            throw new IllegalArgumentException("Invalid document filename.");
        }

        return fileName;
    }

    private String getExtension(String fileName) {

        int dotIndex = fileName.lastIndexOf('.');

        if (dotIndex < 0) {
            throw new IllegalArgumentException("Only PDF, JPG and PNG files are allowed.");
        }

        String extension = fileName.substring(dotIndex + 1)
                .toLowerCase(Locale.ROOT);

        if (!extension.equals("pdf") &&
                !extension.equals("jpg") &&
                !extension.equals("png")) {
            throw new IllegalArgumentException("Only PDF, JPG and PNG files are allowed.");
        }

        return extension;
    }

    private String validateFileSignature(byte[] content, String extension) {

        boolean validPdf = extension.equals("pdf") &&
                content.length >= 5 &&
                content[0] == '%' &&
                content[1] == 'P' &&
                content[2] == 'D' &&
                content[3] == 'F' &&
                content[4] == '-';

        boolean validJpg = extension.equals("jpg") &&
                content.length >= 3 &&
                (content[0] & 0xFF) == 0xFF &&
                (content[1] & 0xFF) == 0xD8 &&
                (content[2] & 0xFF) == 0xFF;

        boolean validPng = extension.equals("png") &&
                content.length >= 8 &&
                (content[0] & 0xFF) == 0x89 &&
                content[1] == 'P' &&
                content[2] == 'N' &&
                content[3] == 'G' &&
                (content[4] & 0xFF) == 0x0D &&
                (content[5] & 0xFF) == 0x0A &&
                (content[6] & 0xFF) == 0x1A &&
                (content[7] & 0xFF) == 0x0A;

        if (validPdf) {
            return "application/pdf";
        }

        if (validJpg) {
            return "image/jpeg";
        }

        if (validPng) {
            return "image/png";
        }

        throw new IllegalArgumentException(
                "The uploaded file content does not match its PDF, JPG or PNG extension."
        );
    }

    public record StoredDocument(
            String storageKey,
            String originalFileName,
            String contentType,
            long fileSize
    ) {}
}