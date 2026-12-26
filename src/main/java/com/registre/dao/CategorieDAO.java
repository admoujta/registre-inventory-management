package com.registre.dao;

import com.registre.models.Categorie;
import java.util.List;
import java.sql.SQLException;

public interface CategorieDAO {

    void ajouter(Categorie categorie) throws SQLException;

    Categorie findById(int id) throws SQLException;

    List<Categorie> findAll() throws SQLException;

    void modifier(Categorie categorie) throws SQLException;

    void supprimer(int id) throws SQLException;
}