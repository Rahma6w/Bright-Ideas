package com.brightideas.service;

/* Bright Ideas — Service métier (ResetRequested) implémentant les règles applicatives et validations. */
/** Published once a reset token is stored; a mailer sends the link. */
public record ResetRequested(String email, String link) { }
