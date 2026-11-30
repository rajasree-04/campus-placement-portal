package com.placement.portal.service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

class ResumeStorageServiceTest {
    @TempDir Path temp;

    @Test
    void storesPdfUsingRandomNameAndReadsItBack() throws Exception {
        ResumeStorageService storage = new ResumeStorageService(temp.toString());
        byte[] pdf = "%PDF-1.4\nExample\n%%EOF".getBytes(java.nio.charset.StandardCharsets.US_ASCII);
        var file = new MockMultipartFile("file", "resume.pdf", "application/pdf", pdf);
        String id = storage.save(file);
        assertTrue(id.matches("[0-9a-f-]{36}\\.pdf"));
        assertArrayEquals(pdf, storage.read(id));
        storage.deleteQuietly(id);
        assertFalse(Files.exists(temp.resolve(id)));
    }

    @Test
    void refusesRenamedNonPdf() {
        ResumeStorageService storage = new ResumeStorageService(temp.toString());
        var file = new MockMultipartFile("file", "fake.pdf", "application/pdf", "not a pdf".getBytes());
        var ex = assertThrows(ResponseStatusException.class, () -> storage.save(file));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void refusesOversizedFiles() {
        ResumeStorageService storage = new ResumeStorageService(temp.toString());
        byte[] bytes = new byte[5 * 1024 * 1024 + 1];
        System.arraycopy("%PDF-".getBytes(), 0, bytes, 0, 5);
        var file = new MockMultipartFile("file", "big.pdf", "application/pdf", bytes);
        var ex = assertThrows(ResponseStatusException.class, () -> storage.save(file));
        assertEquals(HttpStatus.PAYLOAD_TOO_LARGE, ex.getStatusCode());
    }
    @Test
    void refusesToReadResumeSymlinkOutsidePrivateDirectory() throws Exception {
        ResumeStorageService storage = new ResumeStorageService(temp.toString());
        Path outside = Files.createTempFile("sensitive-outside-resume", ".txt");
        try {
            Files.writeString(outside, "private-outside-content");
            String id = java.util.UUID.randomUUID().toString() + ".pdf";
            try {
                Files.createSymbolicLink(temp.resolve(id), outside);
            } catch (UnsupportedOperationException | IOException | SecurityException e) {
                org.junit.jupiter.api.Assumptions.assumeTrue(false,
                    "Test environment cannot create symlinks: " + e.getClass().getSimpleName());
            }
            var error = assertThrows(ResponseStatusException.class, () -> storage.read(id));
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, error.getStatusCode());
        } finally {
            Files.deleteIfExists(outside);
        }
    }

    @Test
    void rejectsSymlinkStorageDirectory() throws Exception {
        Path realDir = Files.createDirectory(temp.resolve("actual"));
        Path alias = temp.resolve("linked");
        try {
            Files.createSymbolicLink(alias, realDir);
        } catch (UnsupportedOperationException | IOException | SecurityException e) {
            org.junit.jupiter.api.Assumptions.assumeTrue(false,
                "Test environment cannot create symlinks");
        }
        assertThrows(IllegalStateException.class,
            () -> new ResumeStorageService(alias.toString()));
    }
}

