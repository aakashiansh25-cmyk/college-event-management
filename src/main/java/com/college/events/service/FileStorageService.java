package com.college.events.service;

import com.college.events.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

/** Saves event posters to uploads/posters/ (served at /uploads/posters/...). */
@Service
public class FileStorageService {

    private static final long MAX_BYTES = 2 * 1024 * 1024; // 2 MB
    private static final Map<String, String> ALLOWED = Map.of(
            "image/jpeg", ".jpg",
            "image/jpg", ".jpg",
            "image/png", ".png");

    private final Path posterDir;

    public FileStorageService(@Value("${app.upload-dir:uploads}") String uploadDir) {
        this.posterDir = Paths.get(uploadDir).toAbsolutePath().normalize().resolve("posters");
        try {
            Files.createDirectories(posterDir);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not create upload folder " + posterDir, e);
        }
    }

    /** Validates and stores the poster. Returns its public URL path, or null if no file was chosen. */
    public String storePoster(MultipartFile file) {
        if (file == null || file.isEmpty()) return null;

        String type = file.getContentType() == null ? "" : file.getContentType().toLowerCase();
        String ext = ALLOWED.get(type);
        if (ext == null) throw new BusinessException("Poster must be a JPG or PNG image.");
        if (file.getSize() > MAX_BYTES) throw new BusinessException("Poster must be 2 MB or smaller.");

        String filename = UUID.randomUUID() + ext;
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, posterDir.resolve(filename), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new BusinessException("Could not save the poster. Please try again.");
        }
        return "/uploads/posters/" + filename;
    }

    /** Best-effort delete of a previously stored poster. */
    public void delete(String publicPath) {
        if (publicPath == null || !publicPath.startsWith("/uploads/posters/")) return;
        String filename = publicPath.substring("/uploads/posters/".length());
        try {
            Path target = posterDir.resolve(filename).normalize();
            if (target.startsWith(posterDir)) Files.deleteIfExists(target);
        } catch (IOException ignored) {
            // leaving an orphaned file is harmless
        }
    }
}
