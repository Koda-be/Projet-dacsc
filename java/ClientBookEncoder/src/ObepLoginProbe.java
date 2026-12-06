import network.ObepClient;

import java.io.Console;
import java.io.IOException;
import java.net.ProtocolException;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

/** Console entry point for checking authentication against an OBEP server. */
public final class ObepLoginProbe {
    private static final int TIMEOUT_MILLIS = 5000;

    private ObepLoginProbe() {
    }

    public static void main(String[] args) {
        int exitCode = run(args);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }

    private static int run(String[] args) {
        if (args.length < 2 || args.length > 3) {
            System.err.println("Usage : ObepLoginProbe <hôte> <port> [fichier-identifiants]");
            return 1;
        }

        try {
            int port = Integer.parseInt(args[1]);
            if (port < 1 || port > 65535) {
                throw new IllegalArgumentException("Le port doit être compris entre 1 et 65535.");
            }
            Credentials credentials = args.length == 3 ? readLoginFile(Path.of(args[2])) : readLoginConsole();
            try (ObepClient client = new ObepClient(args[0], port, TIMEOUT_MILLIS, TIMEOUT_MILLIS)) {
                if (!client.login(credentials.login(), credentials.password())) {
                    System.out.println("LOGIN : authentification refusée.");
                    return 2;
                }
                System.out.println("LOGIN : authentification réussie.");

                if (!client.logout()) {
                    System.err.println("LOGOUT : déconnexion refusée par le serveur.");
                    return 1;
                }
                System.out.println("LOGOUT : déconnexion réussie.");
                return 0;
            } catch (SocketTimeoutException e) {
                System.err.println("Erreur de communication OBEP : délai dépassé.");
            } catch (ProtocolException e) {
                System.err.println("Réponse OBEP invalide : " + e.getMessage());
            } catch (IOException e) {
                System.err.println("Erreur de communication OBEP (" + e.getClass().getSimpleName() + ").");
            }
        } catch (NumberFormatException e) {
            System.err.println("Le port doit être un nombre entier.");
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
        } catch (IOException e) {
            System.err.println("Impossible de lire les identifiants de test.");
        }
        return 1;
    }

    private static Credentials readLoginFile(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        if (lines.size() != 2) {
            throw new IllegalArgumentException("Le fichier doit contenir le login et le mot de passe sur deux lignes.");
        }
        return new Credentials(lines.get(0), lines.get(1));
    }

    private static Credentials readLoginConsole() {
        Console console = System.console();
        if (console == null) {
            throw new IllegalArgumentException("Lancez le programme dans un terminal ou indiquez un fichier d’identifiants local.");
        }
        String login = console.readLine("Compte de test : ");
        char[] password = console.readPassword("Mot de passe : ");
        if (password == null) {
            throw new IllegalArgumentException("Saisie des identifiants interrompue.");
        }
        try {
            return new Credentials(login, new String(password));
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    private record Credentials(String login, String password) {
    }
}
