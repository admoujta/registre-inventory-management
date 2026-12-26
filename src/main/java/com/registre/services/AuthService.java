package com.registre.services;

import com.registre.models.Utilisateur;

public interface AuthService {

    Utilisateur login(String email, String password);

    void logout();

    boolean isConnecte();

    Utilisateur getUtilisateurConnecte();

    boolean isAdmin();

    boolean isGestionnaire();
}