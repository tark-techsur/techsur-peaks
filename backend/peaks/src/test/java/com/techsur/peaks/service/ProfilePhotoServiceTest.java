package com.techsur.peaks.service;

import com.techsur.peaks.repository.ExplorerRepository;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProfilePhotoServiceTest {
    private final ExplorerRepository explorers = mock(ExplorerRepository.class);
    private final ProfilePhotoService photos = new ProfilePhotoService(explorers, "", "us-east-2", "", "", "");

    @Test
    void rejectsDisguisedFilesAndOversizedImagesBeforeStorage() throws Exception {
        var invalid = new MockMultipartFile("file", "photo.png", "image/png", "not an image".getBytes());
        assertEquals(400, assertThrows(ResponseStatusException.class, () -> photos.upload(1L, invalid)).getStatusCode().value());
        var image = new BufferedImage(4097, 1, BufferedImage.TYPE_INT_RGB);
        var bytes = new ByteArrayOutputStream();
        ImageIO.write(image, "png", bytes);
        var oversized = new MockMultipartFile("file", "photo.png", "image/png", bytes.toByteArray());
        assertEquals(400, assertThrows(ResponseStatusException.class, () -> photos.upload(1L, oversized)).getStatusCode().value());
        verifyNoInteractions(explorers);
    }
}
