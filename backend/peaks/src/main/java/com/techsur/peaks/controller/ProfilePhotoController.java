package com.techsur.peaks.controller;

import java.io.IOException;
import com.techsur.peaks.security.CurrentExplorer;
import com.techsur.peaks.service.ProfilePhotoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ProfilePhotoController {
    
    private final CurrentExplorer current;
    private final ProfilePhotoService photos;

    @PostMapping(value = "/me/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> upload(@RequestPart("file") MultipartFile file) throws IOException {
        photos.upload(current.get().getId(), file);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(value = "/explorers/{id}/photo", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> get(@PathVariable Long id) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).contentType(MediaType.IMAGE_PNG).body(photos.get(id));
    }
}
