package network;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** The two fields from the Qt-compatible .client.cfg file. */
public record ServerAddress(String host, int port) {
    public static ServerAddress read(Path file) throws IOException {
        String[] fields = Files.readString(file).strip().split("\\s+");
        if (fields.length != 2) {
            throw new IllegalArgumentException("Deux champs sont attendus : l’hôte et le port.");
        }
        try {
            int port = Integer.parseInt(fields[1]);
            if (port >= 1 && port <= 65535) {
                return new ServerAddress(fields[0], port);
            }
        } catch (NumberFormatException ignored) {
            // Report the same configuration error for an invalid value or range.
        }
        throw new IllegalArgumentException("Le port doit être un nombre entier entre 1 et 65535.");
    }

    @Override
    public String toString() {
        return (host.contains(":") ? "[" + host + "]" : host) + ":" + port;
    }
}
