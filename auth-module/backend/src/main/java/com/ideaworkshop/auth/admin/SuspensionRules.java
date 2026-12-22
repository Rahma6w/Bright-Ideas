package com.ideaworkshop.auth.admin;

import com.ideaworkshop.auth.error.ApiException;
import com.ideaworkshop.auth.user.Role;
import org.springframework.http.HttpStatus;

/** Règles métier de la suspension, séparées du service pour pouvoir les tester sans base de données. */
final class SuspensionRules {

    private SuspensionRules() {
    }

    /**
     * Un administrateur ne peut pas se suspendre lui-même (il se bloquerait), et les comptes
     * administrateur ne se suspendent pas depuis l'application : seuls les membres le peuvent.
     */
    static void checkCanSuspend(String adminId, String targetId, Role targetRole) {
        if (targetId.equals(adminId)) {
            throw new ApiException(HttpStatus.CONFLICT, "You can't suspend your own account.");
        }
        if (targetRole == Role.ADMIN) {
            throw new ApiException(HttpStatus.CONFLICT, "Administrator accounts can't be suspended here.");
        }
    }
}
