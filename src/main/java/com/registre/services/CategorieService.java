package com.registre.services;

import com.registre.models.Categorie;
import java.util.List;

public interface CategorieService {

    void ajouter(Categorie categorie);

    Categorie findById(int id);

    List<Categorie> findAll();

    void modifier(Categorie categorie);

    void supprimer(int id);
}