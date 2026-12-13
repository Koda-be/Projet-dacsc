package purchase.server;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class PurchaseServer {
    public static void main(String[] args) throws IOException {
        Path configPath = Path.of(args.length == 0 ? ".purchase.properties" : args[0]);
        Properties config = new Properties();
        try (InputStream input = Files.newInputStream(configPath)) {
            config.load(input);
        }

        int port = Integer.parseInt(config.getProperty("PORT_PAYMENT"));
        int threadCount = Integer.parseInt(config.getProperty("NTHREAD"));
        if (threadCount < 1) {
            throw new IllegalArgumentException("NTHREAD doit être supérieur à zéro.");
        }

        SocketQueue queue = new SocketQueue();
        try (ServerSocket listener = new ServerSocket(port)) {
            for (int i = 1; i <= threadCount; i++) {
                Thread worker = new Thread(() -> processRequests(queue), "achat-" + i);
                worker.setDaemon(true);
                worker.start();
            }

            System.out.printf("Serveur Achat sur le port %d, %d threads%n",
                    listener.getLocalPort(), threadCount);
            while (true) {
                queue.add(listener.accept());
            }
        }
    }

    private static void processRequests(SocketQueue queue) {
        try {
            while (true) {
                try (Socket socket = queue.take()) {
                    reply(socket);
                } catch (IOException | ClassNotFoundException e) {
                    System.err.println("Échange Achat interrompu : " + e.getMessage());
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void reply(Socket socket) throws IOException, ClassNotFoundException {
        ObjectOutputStream output = new ObjectOutputStream(socket.getOutputStream());
        output.flush();
        ObjectInputStream input = new ObjectInputStream(socket.getInputStream());

        // Échange de test de l'étape 1. Les objets BSPP viendront avec les commandes.
        Object request = input.readObject();
        String response = "PING".equals(request) ? "PONG" : "Commande de test inconnue";
        output.writeObject(response);
        output.flush();
    }
}
