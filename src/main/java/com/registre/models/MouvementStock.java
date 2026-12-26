package com.registre.models;

import com.registre.enums.TypeMouvement;
import java.time.LocalDateTime;

public class MouvementStock {

    private int id;
    private TypeMouvement type;
    private int quantite;
    private LocalDateTime date;
    private Produit produit;
    private Utilisateur utilisateur;

    public MouvementStock() {
    }

    public MouvementStock(TypeMouvement type, int quantite,
                          Produit produit, Utilisateur utilisateur) {

        this.type = type;
        this.quantite = quantite;
        this.produit = produit;
        this.utilisateur = utilisateur;
    }

    public MouvementStock(int id, TypeMouvement type,
                          int quantite, LocalDateTime date,
                          Produit produit, Utilisateur utilisateur) {

        this.id = id;
        this.type = type;
        this.quantite = quantite;
        this.date = date;
        this.produit = produit;
        this.utilisateur = utilisateur;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public TypeMouvement getType() {
        return type;
    }

    public void setType(TypeMouvement type) {
        this.type = type;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public Produit getProduit() {
        return produit;
    }

    public void setProduit(Produit produit) {
        this.produit = produit;
    }

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }

}