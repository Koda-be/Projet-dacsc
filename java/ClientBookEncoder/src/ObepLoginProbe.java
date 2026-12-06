import network.ObepConnection;
import network.ObepFrame;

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
    private static final int MAX_CREDENTIAL_BYTES = 19;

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
            String loginBody = args.length == 3 ? readLoginFile(Path.of(args[2])) : readLoginConsole();
            try (ObepConnection connection = new ObepConnection(args[0], port, TIMEOUT_MILLIS, TIMEOUT_MILLIS)) {
                ObepFrame.Status login = exchangeWithoutResponseBody(connection, ObepFrame.Command.LOGIN, loginBody);
                if (login == ObepFrame.Status.FAILURE) {
                    System.out.println("LOGIN : authentification refusée.");
                    return 2;
                }
                System.out.println("LOGIN : authentification réussie.");

                ObepFrame.Status logout = exchangeWithoutResponseBody(connection, ObepFrame.Command.LOGOUT, "");
                if (logout == ObepFrame.Status.FAILURE) {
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

    private static ObepFrame.Status exchangeWithoutResponseBody(
            ObepConnection connection, ObepFrame.Command command, String body) throws IOException {
        ObepFrame.Response response = connection.exchange(command, body);
        if (!response.body().isEmpty()) {
            throw new ProtocolException(command + " doit répondre sans contenu.");
        }
        return response.status();
    }

    private static String readLoginFile(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        if (lines.size() != 2) {
            throw new IllegalArgumentException("Le fichier doit contenir le login et le mot de passe sur deux lignes.");
        }
        return loginBody(lines.get(0), lines.get(1));
    }

    private static String readLoginConsole() {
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
            return loginBody(login, new String(password));
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    private static String loginBody(String login, String password) {
        validateCredential(login, "Le login");
        validateCredential(password, "Le mot de passe");
        return "ID:0|login:" + login + "|password:" + password;
    }

    private static void validateCredential(String value, String label) {
        if (value == null || value.isEmpty() || value.getBytes(StandardCharsets.UTF_8).length > MAX_CREDENTIAL_BYTES
                || value.indexOf('|') >= 0 || value.indexOf('\0') >= 0
                || value.indexOf('\r') >= 0 || value.indexOf('\n') >= 0) {
            throw new IllegalArgumentException(label + " doit contenir entre 1 et 19 octets UTF-8 sans séparateur ni retour à la ligne.");
        }
    }
}
