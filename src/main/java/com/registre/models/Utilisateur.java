package com.registre.models;

import com.registre.enums.Role;

public class Utilisateur {

    private int id;
    private String nom;
    private String email;
    private String motDePasseHash;
    private String sel;
    private Role role;
    private boolean actif;
    public Utilisateur() {
    }

    public Utilisateur(String nom, String email,
                       String motDePasseHash, String sel,
                       Role role) {

        this.nom = nom;
        this.email = email;
        this.motDePasseHash = motDePasseHash;
        this.sel = sel;
        this.role = role;
        this.actif = true;
    }

    public Utilisateur(int id, String nom, String email,
                       String motDePasseHash, String sel,
                       Role role, boolean actif) {

        this.id = id;
        this.nom = nom;
        this.email = email;
        this.motDePasseHash = motDePasseHash;
        this.sel = sel;
        this.role = role;
        this.actif = actif;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMotDePasseHash() {
        return motDePasseHash;
    }

    public void setMotDePasseHash(String motDePasseHash) {
        this.motDePasseHash = motDePasseHash;
    }

    public String getSel() {
        return sel;
    }

    public void setSel(String sel) {
        this.sel = sel;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }

}