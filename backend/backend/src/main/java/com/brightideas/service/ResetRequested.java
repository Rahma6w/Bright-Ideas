package com.brightideas.service;

/** Published once a reset token is stored; a mailer sends the link. */
public record ResetRequested(String email, String link) { }
