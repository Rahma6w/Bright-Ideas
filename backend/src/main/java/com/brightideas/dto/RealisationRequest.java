package com.brightideas.dto;

/* Bright Ideas — DTO (RealisationRequest) définissant le contrat d'échange JSON de l'API REST. */
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

/** The members the author invites to the team. */
public record RealisationRequest(@NotEmpty(message = "Invite at least one member.") @Size(max = 30, message = "A team can start with up to 30 members.") List<String> memberIds) { }
