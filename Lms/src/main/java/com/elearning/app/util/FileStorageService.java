package com.elearning.app.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Service
@Slf4j
public class FileStorageService {

    private final String uploadDir = "uploads/";

    public FileStorageService() {
        File folder = new File(uploadDir);
        if (!folder.exists()) {
            folder.mkdirs();
        }
    }

    // ---------------- STORE FILE ----------------
    public String storeFile(MultipartFile file) throws IOException {

        if (file.isEmpty()) throw new IOException("File is empty");

        String ext = getFileExtension(file.getOriginalFilename());
        String filename = UUID.randomUUID().toString() + "." + ext;

        Path path = Paths.get(uploadDir + filename);

        Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

        log.info("Stored file: {}", path);

        return filename;
    }

    // ---------------- DELETE FILE ----------------
    public void deleteFile(String filename) throws IOException {
        if (filename == null || filename.isEmpty()) return;

        Path path = Paths.get(uploadDir + filename);

        if (Files.exists(path)) {
            Files.delete(path);
            log.info("Deleted file: {}", path);
        }
    }

    // ---------------- HELPER ----------------
    private String getFileExtension(String name) {
        if (name == null) return "";
        int dot = name.lastIndexOf(".");
        return (dot == -1) ? "" : name.substring(dot + 1);
    }
}
