package com.brightideas.controller;

import com.brightideas.security.AuthenticatedUser;

final class Viewer {

    private Viewer() {
    }

    /** Id of the signed-in user, or null for an anonymous visitor on a public endpoint. */
    static String idOf(AuthenticatedUser user) {
        return user == null ? null : user.id();
    }
}
