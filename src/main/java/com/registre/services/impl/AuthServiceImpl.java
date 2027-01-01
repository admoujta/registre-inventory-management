package com.registre.services.impl;

import com.registre.dao.UtilisateurDAO;
import com.registre.dao.impl.UtilisateurDAOImpl;
import com.registre.exceptions.AuthentificationException;
import com.registre.models.Utilisateur;
import com.registre.services.AuthService;
import com.registre.utils.PasswordUtils;
import com.registre.utils.SessionManager;

import java.sql.SQLException;
import java.util.Locale;

public class AuthServiceImpl implements AuthService {

    private final UtilisateurDAO utilisateurDAO =
            new UtilisateurDAOImpl();

    @Override
    public Utilisateur login(String email, String password) {

        SessionManager.fermerSession();

        if (email == null || email.isBlank()
                || password == null || password.isBlank()) {

            throw new AuthentificationException(
                    "E-mail et mot de passe obligatoires"
            );
        }

        try {
            Utilisateur utilisateur = utilisateurDAO.findByEmail(
                    email.trim().toLowerCase(Locale.ROOT)
            );

            if (utilisateur == null) {
                throw new AuthentificationException(
                        "E-mail ou mot de passe incorrect"
                );
            }

            if (!PasswordUtils.verifyPassword(
                    password,
                    utilisateur.getSel(),
                    utilisateur.getMotDePasseHash())) {

                throw new AuthentificationException(
                        "E-mail ou mot de passe incorrect"
                );
            }

            if (!utilisateur.isActif()) {
                throw new AuthentificationException(
                        "Ce compte est désactivé"
                );
            }

            SessionManager.ouvrirSession(utilisateur);

            return SessionManager.getUtilisateurConnecte();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur lors de l'authentification", e
            );
        }
    }

    @Override
    public void logout() {
        SessionManager.fermerSession();
    }

    @Override
    public boolean isConnecte() {
        return SessionManager.isConnecte();
    }

    @Override
    public Utilisateur getUtilisateurConnecte() {
        return SessionManager.getUtilisateurConnecte();
    }

    @Override
    public boolean isAdmin() {
        return SessionManager.isAdmin();
    }

    @Override
    public boolean isGestionnaire() {
        return SessionManager.isGestionnaire();
    }
}
