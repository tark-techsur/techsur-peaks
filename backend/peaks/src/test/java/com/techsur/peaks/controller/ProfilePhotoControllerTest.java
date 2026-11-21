package com.techsur.peaks.controller;

import com.techsur.peaks.entity.Explorer;
import com.techsur.peaks.security.CurrentExplorer;
import com.techsur.peaks.service.ProfilePhotoService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import static org.mockito.Mockito.*;

class ProfilePhotoControllerTest {
    @Test
    void uploadUsesAuthenticatedExplorer() throws Exception {
        var current = mock(CurrentExplorer.class);
        var photos = mock(ProfilePhotoService.class);
        var explorer = new Explorer(); explorer.setId(42L);
        when(current.get()).thenReturn(explorer);
        var file = new MockMultipartFile("file", new byte[]{1});
        new ProfilePhotoController(current, photos).upload(file);
        verify(photos).upload(42L, file);
    }
}
