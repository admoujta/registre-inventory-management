package com.registre.utils;

import com.registre.exceptions.ValidationException;
import com.registre.services.UtilisateurService;
import com.registre.services.impl.UtilisateurServiceImpl;

import java.io.Console;
import java.util.Arrays;

public class AdminInitializer {

    public static void main(String[] args) {

        UtilisateurService service =
                new UtilisateurServiceImpl();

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

        try {
            service.initialiserAdmin(nom, email, new String(password));
            System.out.println("Administrateur créé.");
        } catch (ValidationException e) {
            System.err.println(e.getMessage());
        } catch (RuntimeException e) {
            System.err.println("Initialisation impossible. Vérifiez la configuration MySQL.");
        } finally {
            Arrays.fill(password, '\0');
        }
    }
}
