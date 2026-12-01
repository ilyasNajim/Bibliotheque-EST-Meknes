package ma.ests.biblio;

import ma.ests.biblio.util.HashUtil;

import java.io.Console;
import java.util.Arrays;

public final class PasswordHashGenerator {

    private PasswordHashGenerator() {
    }

    public static void main(String[] args) {
        Console console = System.console();
        if (console == null) {
            System.err.println("Lancez cette commande depuis PowerShell ou un terminal.");
            return;
        }

        char[] password = console.readPassword("Mot de passe du compte administrateur : ");
        if (password == null || password.length < 12) {
            System.err.println("Choisissez un mot de passe d'au moins 12 caractères.");
            if (password != null) Arrays.fill(password, '\0');
            return;
        }

        try {
            System.out.println("Hash BCrypt à coller dans la base :");
            System.out.println(HashUtil.hashPassword(new String(password)));
        } finally {
            Arrays.fill(password, '\0');
        }
    }
}
