package com.brightideas.service;

import com.mongodb.client.gridfs.model.GridFSFile;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsResource;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;

/**
 * Stockage persistant des médias (images, vidéos, documents) dans MongoDB GridFS,
 * avec repli sur le disque local si le fichier existe déjà en local.
 */
@Service
/** Définition de class MediaStorageService. */
public class MediaStorageService {
    private static final long MAX_SIZE = 20L * 1024 * 1024;
    private static final Set<String> ALLOWED = Set.of("png", "jpg", "jpeg", "gif", "webp", "pdf", "doc", "docx", "ppt", "pptx", "mp4", "webm", "mov");
    private static final Set<String> VIDEOS = Set.of("mp4", "webm", "mov");
    private static final long MAX_VIDEO_SIZE = 50L * 1024 * 1024;

    private final GridFsTemplate gridFsTemplate;
    @Value("${app.upload-dir:./uploads}") private String uploadDir;

    public MediaStorageService(GridFsTemplate gridFsTemplate) {
        this.gridFsTemplate = gridFsTemplate;
    }

    /** Valide la taille/extension puis enregistre le fichier dans GridFS et retourne son URL publique. */
    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a file to upload.");
        String original = file.getOriginalFilename() == null ? "attachment" : Paths.get(file.getOriginalFilename()).getFileName().toString();
        String extension = original.contains(".") ? original.substring(original.lastIndexOf('.') + 1).toLowerCase() : "";
        if (!ALLOWED.contains(extension)) throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Allowed files: images, videos (MP4, WebM, MOV), PDF, DOC/DOCX and PPT/PPTX.");
        boolean video = VIDEOS.contains(extension);
        if (file.getSize() > (video ? MAX_VIDEO_SIZE : MAX_SIZE))
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, video ? "Videos must be 50 MB or smaller." : "Files must be 20 MB or smaller.");
        String storedName = UUID.randomUUID() + "." + extension;
        String contentType = file.getContentType();
        if (contentType == null || contentType.isBlank()) {
            contentType = MediaTypeFactory.getMediaType(storedName).map(MediaType::toString).orElse(MediaType.APPLICATION_OCTET_STREAM_VALUE);
        }
        try {
            gridFsTemplate.store(file.getInputStream(), storedName, contentType);
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not save the attachment.");
        }
        return "/uploads/" + storedName;
    }

    /** Charge un média depuis GridFS (ou depuis ./uploads en local) pour le servir via HTTP. */
    public StoredMedia load(String filename) {
        GridFSFile gridFile = gridFsTemplate.findOne(Query.query(Criteria.where("filename").is(filename)));
        if (gridFile != null) {
            GridFsResource resource = gridFsTemplate.getResource(gridFile);
            String contentType = resource.getContentType();
            return new StoredMedia(resource, contentType);
        }
        Path diskFile = Path.of(uploadDir).toAbsolutePath().normalize().resolve(filename).normalize();
        if (Files.isRegularFile(diskFile)) {
            String contentType = MediaTypeFactory.getMediaType(filename).map(MediaType::toString).orElse(MediaType.APPLICATION_OCTET_STREAM_VALUE);
            return new StoredMedia(new FileSystemResource(diskFile), contentType);
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "File not found.");
    }

    /** Définition de record StoredMedia. */
    public record StoredMedia(Resource resource, String contentType) {}
}
