package com.brightideas.dto;

/* Bright Ideas — DTO (DisplayBadgesRequest) définissant le contrat d'échange JSON de l'API REST. */
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/** The badges a member wants to show on their profile. An empty list means "show all of them". */
public record DisplayBadgesRequest(
    @NotNull(message = "Choose your badges.") @Size(max = 3, message = "You can show up to 3 badges.") List<String> badges
) { }
