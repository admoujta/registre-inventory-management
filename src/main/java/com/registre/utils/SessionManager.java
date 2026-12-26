package com.registre.utils;

import com.registre.models.Utilisateur;
import com.registre.enums.Role;

public class SessionManager {

    private static Utilisateur utilisateurConnecte;

    private SessionManager() {
    }

    public static void ouvrirSession(Utilisateur utilisateur) {
        utilisateurConnecte = utilisateur;
    }

    public static Utilisateur getUtilisateurConnecte() {
        return utilisateurConnecte;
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