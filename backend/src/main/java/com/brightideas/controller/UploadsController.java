package com.brightideas.controller;

import com.brightideas.service.MediaStorageService;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.TimeUnit;

/**
 * Sert les fichiers téléversés (/uploads/{filename}) depuis MongoDB GridFS avec cache HTTP public.
 */
@RestController
/** Définition de class UploadsController. */
public class UploadsController {
    private final MediaStorageService storage;

    public UploadsController(MediaStorageService storage) {
        this.storage = storage;
    }

    /** Endpoint HTTP (@GetMapping) traitant cette requête REST. */
    @GetMapping("/uploads/{filename:.+}")
    /** Méthode serve : exécute cette opération métier. */
    public ResponseEntity<Resource> serve(@PathVariable String filename) {
        MediaStorageService.StoredMedia media = storage.load(filename);
        MediaType type = MediaType.APPLICATION_OCTET_STREAM;
        if (media.contentType() != null && !media.contentType().isBlank()) {
            type = MediaType.parseMediaType(media.contentType());
        }
        return ResponseEntity.ok()
            .contentType(type)
            .cacheControl(CacheControl.maxAge(365, TimeUnit.DAYS).cachePublic())
            .body(media.resource());
    }
}
