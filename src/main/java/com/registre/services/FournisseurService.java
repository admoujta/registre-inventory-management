package com.registre.services;

import com.registre.models.Fournisseur;
import java.util.List;

public interface FournisseurService {

    void ajouter(Fournisseur fournisseur);

    Fournisseur findById(int id);

    List<Fournisseur> findAll();

    void modifier(Fournisseur fournisseur);

    void supprimer(int id);
}