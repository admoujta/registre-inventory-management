package com.registre.utils;

import com.registre.models.Utilisateur;
import com.registre.enums.Role;

public class SessionManager {

    private static volatile Utilisateur utilisateurConnecte;

    private SessionManager() {
    }

    public static void ouvrirSession(Utilisateur utilisateur) {
        if (utilisateur == null || !utilisateur.isActif() || utilisateur.getRole() == null) {
            throw new IllegalArgumentException("Compte invalide");
        }
        utilisateurConnecte = profil(utilisateur);
    }

    // La session ne conserve ni le sel ni le mot de passe haché.
    private static Utilisateur profil(Utilisateur u) {
        return new Utilisateur(u.getId(), u.getNom(), u.getEmail(), null, null,
                u.getRole(), u.isActif());
    }

    public static Utilisateur getUtilisateurConnecte() {
        return utilisateurConnecte == null ? null : profil(utilisateurConnecte);
    }

    public static boolean isConnecte() {
        return utilisateurConnecte != null;
    }

    public static boolean isAdmin() {
        return isConnecte() &&
                utilisateurConnecte.getRole() == Role.ADMIN;
    }

    public static boolean isGestionnaire() {
        return isConnecte() &&
                utilisateurConnecte.getRole() == Role.GESTIONNAIRE;
    }

    public static void fermerSession() {
        utilisateurConnecte = null;
    }
}