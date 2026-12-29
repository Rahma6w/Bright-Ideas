package com.brightideas.controller;

/* Bright Ideas — Contrôleur REST (MediaController) exposant les endpoints HTTP de ce module. */
import com.brightideas.service.MediaStorageService;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.Map;

@RestController @RequestMapping("/api/media")
/** Définition de class MediaController. */
public class MediaController {
    private final MediaStorageService storage;
    public MediaController(MediaStorageService storage) { this.storage = storage; }
    /** Endpoint HTTP (@PostMapping) traitant cette requête REST. */
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    /** Méthode upload : exécute cette opération métier. */
    public Map<String, String> upload(@RequestPart("file") @NotNull MultipartFile file, @AuthenticationPrincipal Jwt jwt) {
        return Map.of("url", storage.store(file));
    }
}
