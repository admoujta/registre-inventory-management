package com.registre.utils;

import com.registre.models.Utilisateur;
import com.registre.enums.Role;
import com.registre.services.UtilisateurService;
import com.registre.services.impl.UtilisateurServiceImpl;

import java.io.Console;
import java.util.Arrays;

public class AdminInitializer {

    public static void main(String[] args) {

        UtilisateurService service =
                new UtilisateurServiceImpl();

        boolean adminExiste = service.findAll()
                .stream()
                .anyMatch(u -> u.getRole() == Role.ADMIN);

        if (adminExiste) {
            System.out.println("Un administrateur existe deja.");
            return;
        }

        Console console = System.console();

        if (console == null) {
            System.out.println("Lancez depuis un terminal.");
            return;
        }

        String nom = console.readLine("Nom : ");
        String email = console.readLine("Email : ");

        char[] password = console.readPassword(
                "Mot de passe : "
        );

        if (password == null) {
            return;
        }

        Utilisateur admin = new Utilisateur();

        admin.setNom(nom);
        admin.setEmail(email);
        admin.setRole(Role.ADMIN);

        try {
            service.ajouter(admin, new String(password));

            System.out.println("Administrateur cree avec succes.");

        } finally {
            Arrays.fill(password, '\0');
        }
    }
}