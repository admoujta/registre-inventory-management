package com.registre.utils;

import com.registre.exceptions.AutorisationException;
import com.registre.dao.UtilisateurDAO;
import com.registre.dao.impl.UtilisateurDAOImpl;
import com.registre.models.Utilisateur;
import java.sql.SQLException;

public class SecurityUtils {

    private static final UtilisateurDAO comptes = new UtilisateurDAOImpl();

    private SecurityUtils() {
    }

    public static void requireLogin() {

        if (!SessionManager.isConnecte()) {
            throw new AutorisationException(
                    "Vous devez vous connecter"
            );
        }

        // Une session ouverte avant un changement de rôle ne doit pas garder ses droits.
        try {
            Utilisateur session = SessionManager.getUtilisateurConnecte();
            if (!comptes.sessionValide(session.getId(), session.getRole())) {
                SessionManager.fermerSession();
                throw new AutorisationException("Session expirée. Veuillez vous reconnecter.");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Impossible de vérifier la session.", e);
        }
    }

    public static void requireAdmin() {

        requireLogin();

        if (!SessionManager.isAdmin()) {
            throw new AutorisationException(
                    "Accès réservé aux administrateurs"
            );
        }
    }
}