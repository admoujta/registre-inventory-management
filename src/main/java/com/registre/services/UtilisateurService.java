package com.registre.services;

import com.registre.models.Utilisateur;
import java.util.List;

public interface UtilisateurService {

    void initialiserAdmin(String nom, String email, String password);

    void ajouter(Utilisateur utilisateur, String password);

    Utilisateur findById(int id);

    Utilisateur findByEmail(String email);

    List<Utilisateur> findAll();

    void modifier(Utilisateur utilisateur);

    void supprimer(int id);

    void activer(int id);

    void desactiver(int id);

    void changerMotDePasse(int id, String password);
}