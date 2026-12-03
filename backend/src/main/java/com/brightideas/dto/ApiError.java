package com.brightideas.dto;

import java.util.Map;

/** Body of every error response. "errors" maps a field name to its message. */
public record ApiError(String message, Map<String, String> errors) { }
