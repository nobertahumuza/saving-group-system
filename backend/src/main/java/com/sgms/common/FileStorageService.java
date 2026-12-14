package com.sgms.common;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {
    private final Path root;
    private static final Set<String> ALLOWED = Set.of(
            "application/pdf", "image/jpeg", "image/png", "image/webp", "image/gif"
    );

    public FileStorageService(@Value("${app.storage.upload-dir:./uploads}") String uploadDir) throws IOException {
        this.root = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(this.root);
    }

    public StoredFile store(MultipartFile file, String subdir) throws IOException {
        if (file == null || file.isEmpty()) throw new BadRequestException("File is required");
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED.contains(contentType.toLowerCase())) {
            throw new BadRequestException("Unsupported file type. Allowed: PDF, JPG, PNG, WEBP, GIF");
        }
        String original = file.getOriginalFilename() == null ? "upload" : Path.of(file.getOriginalFilename()).getFileName().toString();
        String ext = "";
        int dot = original.lastIndexOf('.');
        if (dot >= 0) ext = original.substring(dot).toLowerCase();
        String safeName = UUID.randomUUID().toString().replace("-", "") + ext;
        Path dir = root.resolve(subdir == null ? "misc" : subdir).normalize();
        if (!dir.startsWith(root)) throw new BadRequestException("Invalid storage path");
        Files.createDirectories(dir);
        Path target = dir.resolve(safeName);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        return new StoredFile(safeName, original, contentType, file.getSize(), target.toString());
    }

    public Path load(String storagePath) {
        Path p = Paths.get(storagePath).toAbsolutePath().normalize();
        if (!p.startsWith(root)) throw new BadRequestException("Invalid file path");
        if (!Files.exists(p)) throw new ResourceNotFoundException("File not found");
        return p;
    }

    public record StoredFile(String fileName, String originalName, String contentType, long size, String storagePath) {}
}
