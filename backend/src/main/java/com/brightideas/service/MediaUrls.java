package com.brightideas.service;

/* Bright Ideas — Service métier (MediaUrls) implémentant les règles applicatives et validations. */
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.regex.Pattern;

/**
 * Only files we serve ourselves may be attached: uploads returned by /api/media, or demo files bundled with the
 * front end. This keeps "javascript:" and third-party links out of ideas and profiles.
 */
final class MediaUrls {
    private static final Pattern ANY = Pattern.compile("^(/uploads/[0-9a-fA-F-]{36}\\.(png|jpe?g|gif|webp|pdf|docx?|pptx?|mp4|webm|mov)|/assets/(images|videos|avatars)/[A-Za-z0-9_-]+\\.(png|jpe?g|gif|webp|svg|mp4))$");
    private static final Pattern IMAGE = Pattern.compile("^.*\\.(png|jpe?g|gif|webp|svg)$");
    private MediaUrls() {}

    static void requireOwnFile(String url) {
        if (url == null || !ANY.matcher(url).matches()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Attachments must be uploaded through Bright Ideas.");
    }
    /** Returns null for a blank value. */
    static String optionalImage(String url) {
        if (url == null || url.isBlank()) return null;
        requireOwnFile(url);
        if (!IMAGE.matcher(url).matches()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose an image file.");
        return url;
    }
}
