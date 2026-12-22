package com.ideaworkshop.auth.admin;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.ideaworkshop.auth.error.ApiException;
import com.ideaworkshop.auth.user.Role;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

class SuspensionRulesTest {

    @Test
    void anAdministratorCanSuspendAMember() {
        assertDoesNotThrow(() -> SuspensionRules.checkCanSuspend("admin", "member", Role.MEMBER));
    }

    @Test
    void anAdministratorCannotSuspendHimself() {
        ApiException error = assertThrows(ApiException.class,
                () -> SuspensionRules.checkCanSuspend("admin", "admin", Role.ADMIN));
        assertEquals(HttpStatus.CONFLICT, error.getStatus());
    }

    @Test
    void anotherAdministratorCannotBeSuspended() {
        ApiException error = assertThrows(ApiException.class,
                () -> SuspensionRules.checkCanSuspend("admin", "other-admin", Role.ADMIN));
        assertEquals(HttpStatus.CONFLICT, error.getStatus());
    }
}
