package com.registre.utils;

import com.registre.exceptions.AutorisationException;

public class SecurityUtils {

    private SecurityUtils() {
    }

    public static void requireLogin() {

        if (!SessionManager.isConnecte()) {
            throw new AutorisationException(
                    "Vous devez vous connecter"
            );
        }
    }

    public static void requireAdmin() {

        requireLogin();

        if (!SessionManager.isAdmin()) {
            throw new AutorisationException(
                    "Acces reserve aux administrateurs"
            );
        }
    }
}