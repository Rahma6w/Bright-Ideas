package com.brightideas.dto;

import com.brightideas.entity.MediaType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Only http(s) URLs or site-relative paths are accepted (no javascript: or protocol-relative URLs). */
public record MediaRequest(
        @NotNull MediaType type,
        @NotBlank @Pattern(regexp = "^(https?://|/(?!/)).{1,500}$", message = "must be an http(s) URL or a path starting with /") String src,
        @Pattern(regexp = "^(https?://|/(?!/)).{1,500}$", message = "must be an http(s) URL or a path starting with /") String poster,
        @Size(max = 200) String alt) {}
