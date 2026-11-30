package com.placement.portal.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ResumeStorageService {
    private static final long MAX_BYTES = 5L * 1024 * 1024;
    private final Path directory;

    public ResumeStorageService(@Value("${app.resume.storage-directory}") String path) {
        this.directory = Paths.get(path).toAbsolutePath().normalize();
        try {
            // Do not allow the configured leaf storage directory to redirect
            // uploaded files into another path through a symlink.
            if (Files.isSymbolicLink(directory)) throw new IOException("Symlink directory rejected");
            Files.createDirectories(directory);
            if (Files.isSymbolicLink(directory)) throw new IOException("Symlink directory rejected");
        } catch (IOException e) {
            throw new IllegalStateException("Cannot prepare resume directory", e);
        }
    }

    public String save(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a PDF file");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "Maximum PDF size is 5 MB");
        }
        // Filename and Content-Type are client-controlled: validate, but do not trust either alone.
        String original = file.getOriginalFilename();
        if (original == null || !original.toLowerCase(java.util.Locale.ROOT).endsWith(".pdf")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only .pdf files are accepted");
        }
        String storedName = UUID.randomUUID() + ".pdf";
        Path destination = safePath(storedName);
        try (InputStream in = file.getInputStream()) {
            byte[] header = in.readNBytes(5);
            if (!java.util.Arrays.equals(header, "%PDF-".getBytes(java.nio.charset.StandardCharsets.US_ASCII))) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File does not have a PDF signature");
            }
            // Use CREATE_NEW: an existing filename cannot be overwritten.
            try (var out = Files.newOutputStream(destination, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)) {
                out.write(header);
                byte[] buffer = new byte[8192];
                long bytes = header.length;
                int read;
                while ((read = in.read(buffer)) != -1) {
                    bytes += read;
                    if (bytes > MAX_BYTES) {
                        throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "Maximum PDF size is 5 MB");
                    }
                    out.write(buffer, 0, read);
                }
            }
            return storedName;
        } catch (ResponseStatusException ex) {
            deleteQuietly(storedName);
            throw ex;
        } catch (IOException ex) {
            deleteQuietly(storedName);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to store resume", ex);
        }
    }

    public byte[] read(String storedName) {
        Path file = safePath(storedName);
        try {
            // Never follow a symlink planted at a stored resume filename.
            // The NOFOLLOW_LINKS option also guards against a later swap.
            try (InputStream in = Files.newInputStream(file, LinkOption.NOFOLLOW_LINKS)) {
                byte[] bytes = in.readNBytes((int) MAX_BYTES + 1);
                if (bytes.length > MAX_BYTES) {
                    throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                        "Stored resume exceeds permitted size");
                }
                return bytes;
            }
        } catch (NoSuchFileException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Resume file is missing");
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to read resume", ex);
        }
    }

    public void deleteQuietly(String storedName) {
        if (storedName == null) return;
        try { Files.deleteIfExists(safePath(storedName)); }
        catch (IOException | ResponseStatusException ignored) { /* Log/monitor this in production. */ }
    }

    private Path safePath(String name) {
        if (name == null || !name.matches("[0-9a-fA-F-]{36}\\.pdf")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid stored resume ID");
        }
        Path result = directory.resolve(name).normalize();
        if (!result.getParent().equals(directory)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid resume path");
        }
        return result;
    }
}
