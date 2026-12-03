package com.brightideas.entity;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Media attached to an idea, embedded in the idea document.
 * Shape expected by the frontend: { type, src, alt } or { type: 'video', src, poster, alt }.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record Media(MediaType type, String src, String poster, String alt) {}
