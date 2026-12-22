package com.ideaworkshop.auth.user;

/** GUEST existe uniquement en session ; seuls MEMBER et ADMIN sont enregistrés en base. */
public enum Role {
    GUEST,
    MEMBER,
    ADMIN
}
