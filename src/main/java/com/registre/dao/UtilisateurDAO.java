package com.registre.dao;

import com.registre.models.Utilisateur;
import com.registre.enums.Role;
import java.util.List;
import java.sql.SQLException;

public interface UtilisateurDAO {

    boolean sessionValide(int id, Role role) throws SQLException;

    void ajouterPremierAdmin(Utilisateur admin) throws SQLException;

    void ajouter(Utilisateur utilisateur) throws SQLException;

    Utilisateur findById(int id) throws SQLException;

    Utilisateur findByEmail(String email) throws SQLException;

    List<Utilisateur> findAll() throws SQLException;

    void modifier(Utilisateur utilisateur) throws SQLException;

    void supprimer(int id) throws SQLException;
}