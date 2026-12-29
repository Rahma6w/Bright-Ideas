package com.brightideas.dto;

/* Bright Ideas — DTO (TeamItemRequest) définissant le contrat d'échange JSON de l'API REST. */
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Add or change a sticky note or a task. When changing, only the fields that are sent are changed. */
public record TeamItemRequest(
    @Pattern(regexp = "STICKY|TASK", message = "Kind must be STICKY or TASK.") String kind,
    @Size(max = 300, message = "Keep it under 300 characters.") String text,
    @Size(max = 20) String color,
    @Min(0) @Max(5000) Integer x,
    @Min(0) @Max(5000) Integer y,
    @Pattern(regexp = "TODO|DOING|DONE", message = "Column must be TODO, DOING or DONE.") String column) { }
