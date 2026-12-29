package com.brightideas.service;

/* Bright Ideas — Service métier (Emails) implémentant les règles applicatives et validations. */
import java.util.Locale;

final class Emails {
    private Emails() {}
    static String normalize(String email) { return email.trim().toLowerCase(Locale.ROOT); }
}
