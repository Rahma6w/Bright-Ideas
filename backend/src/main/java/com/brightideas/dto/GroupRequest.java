package com.brightideas.dto;

/* Bright Ideas — DTO (GroupRequest) définissant le contrat d'échange JSON de l'API REST. */
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Creates a group conversation. The creator is added automatically. */
public record GroupRequest(
    @NotBlank(message = "Give the group a name.") @Size(max = 60, message = "Use 60 characters or fewer.") String title,
    @NotEmpty(message = "Choose at least one member.") @Size(max = 30, message = "A group can start with up to 30 members.") List<String> memberIds) { }
