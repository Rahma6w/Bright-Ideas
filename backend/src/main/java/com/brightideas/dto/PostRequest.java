package com.brightideas.dto;

/* Bright Ideas — DTO (PostRequest) définissant le contrat d'échange JSON de l'API REST. */
import com.brightideas.entity.Category;
import com.brightideas.entity.PostStatus;
import com.brightideas.entity.Visibility;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Définition de record PostRequest. */
public record PostRequest(
    @NotBlank @Size(max = 120) String title,
    @NotBlank @Size(max = 10000) String description,
    @NotNull Category category,
    @NotNull Visibility visibility,
    @NotNull PostStatus status,
    @Size(max = 10, message = "Attach at most 10 files.") List<@Size(max = 500) String> mediaUrls,
    Boolean communityReactionEnabled
) { }
