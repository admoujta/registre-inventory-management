package com.registre.dao;

import com.registre.models.Fournisseur;
import java.util.List;
import java.sql.SQLException;

public interface FournisseurDAO {

    void ajouter(Fournisseur fournisseur) throws SQLException;

    Fournisseur findById(int id) throws SQLException;

    List<Fournisseur> findAll() throws SQLException;

    void modifier(Fournisseur fournisseur) throws SQLException;

    void supprimer(int id) throws SQLException;
}