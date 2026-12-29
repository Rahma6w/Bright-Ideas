package com.brightideas.config;

/* Bright Ideas — Configuration Spring Boot (WebConfig) (sécurité, web ou initialisation). */
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Configuration
/** Définition de class WebConfig. */
public class WebConfig implements WebMvcConfigurer {
    @Value("${app.upload-dir:./uploads}") private String uploadDir;
    @Override public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path directory = Path.of(uploadDir).toAbsolutePath().normalize();
        // The folder must exist now: only then does its address end with "/" and uploads can be served on a first run.
        try { Files.createDirectories(directory); }
        catch (IOException ex) { throw new UncheckedIOException("Cannot create the upload folder " + directory, ex); }
        String location = directory.toUri().toString();
        registry.addResourceHandler("/uploads/**").addResourceLocations(location);
    }
}
