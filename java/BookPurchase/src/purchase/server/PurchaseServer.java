package purchase.server;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Properties;
import purchase.dao.BookDAO;
import purchase.dao.CaddyDAO;
import purchase.dao.ClientDAO;
import purchase.model.Client;
import purchase.protocol.CaddyItemRequest;
import purchase.protocol.CaddyRequest;
import purchase.protocol.ClientRequest;
import purchase.protocol.ClientResponse;
import purchase.protocol.SelectBookRequest;
import purchase.protocol.SelectBookResponse;

public final class PurchaseServer {
    public static void main(String[] args) throws IOException, SQLException {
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
        try (Connection connection = DriverManager.getConnection(config.getProperty("DB_URL"),
                     config.getProperty("DB_USER"), config.getProperty("DB_PASSWORD"));
             ServerSocket listener = new ServerSocket(port)) {
            BookDAO books = new BookDAO(connection);
            ClientDAO clients = new ClientDAO(connection);
            CaddyDAO caddies = new CaddyDAO(connection);
            for (int i = 1; i <= threadCount; i++) {
                Thread worker = new Thread(() -> processRequests(queue, books, clients, caddies), "achat-" + i);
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

    private static void processRequests(SocketQueue queue, BookDAO books, ClientDAO clients, CaddyDAO caddies) {
        try {
            while (true) {
                try (Socket socket = queue.take()) {
                    reply(socket, books, clients, caddies);
                } catch (IOException | ClassNotFoundException e) {
                    System.err.println("Échange Achat interrompu : " + e.getMessage());
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void reply(Socket socket, BookDAO books, ClientDAO clients, CaddyDAO caddies)
            throws IOException, ClassNotFoundException {
        ObjectOutputStream output = new ObjectOutputStream(socket.getOutputStream());
        output.flush();
        ObjectInputStream input = new ObjectInputStream(socket.getInputStream());

        Object request = input.readObject();
        Object response = "PING".equals(request) ? "PONG" : "Commande de test inconnue";
        if (request instanceof SelectBookRequest selectBook) {
            response = selectBooks(books, selectBook);
        } else if (request instanceof ClientRequest client) {
            response = findClient(clients, client);
        } else if (request instanceof CaddyItemRequest item) {
            response = changeItem(caddies, item);
        } else if (request instanceof CaddyRequest caddy) {
            response = finishCaddy(caddies, caddy);
        }
        output.writeObject(response);
        output.flush();
    }

    private static boolean finishCaddy(CaddyDAO caddies, CaddyRequest request) {
        if (request.command() == null || request.clientId() < 1) {
            return false;
        }
        try {
            return switch (request.command()) {
                case CANCEL_CADDY -> caddies.cancel(request.clientId());
                case PAY_CADDY -> caddies.pay(request.clientId());
            };
        } catch (SQLException e) {
            System.err.println("Échec " + request.command() + " : " + e.getMessage());
            return false;
        }
    }

    private static boolean changeItem(CaddyDAO caddies, CaddyItemRequest item) {
        if (item.command() == null || item.clientId() < 1 || item.bookId() < 1 || item.quantity() < 1) {
            return false;
        }
        int change = switch (item.command()) {
            case ADD_CADDY_ITEM -> item.quantity();
            case DEL_CADDY_ITEM -> -item.quantity();
        };
        try {
            return caddies.changeQuantity(item.clientId(), item.bookId(), change);
        } catch (SQLException e) {
            System.err.println("Échec " + item.command() + " : " + e.getMessage());
            return false;
        }
    }

    private static ClientResponse findClient(ClientDAO clients, ClientRequest request) {
        if (request.lastName() == null || request.firstName() == null) {
            return new ClientResponse(null, "Le nom et le prénom sont requis.");
        }
        String lastName = request.lastName().strip();
        String firstName = request.firstName().strip();
        if (lastName.isEmpty() || firstName.isEmpty()
                || lastName.length() > Client.MAX_NAME_LENGTH
                || firstName.length() > Client.MAX_NAME_LENGTH) {
            return new ClientResponse(null, "Le nom et le prénom doivent contenir de 1 à 50 caractères.");
        }

        try {
            Integer id = clients.findOrCreate(lastName, firstName, request.newClient());
            return new ClientResponse(id, id == null ? "Client introuvable." : null);
        } catch (SQLException e) {
            System.err.println("Échec CLIENT : " + e.getMessage());
            return new ClientResponse(null, "Recherche ou création du client indisponible.");
        }
    }

    private static SelectBookResponse selectBooks(BookDAO books, SelectBookRequest request) {
        if (request.criteria() == null) {
            return new SelectBookResponse(new ArrayList<>(), "Critères manquants.");
        }
        try {
            return new SelectBookResponse(books.search(request.criteria()), null);
        } catch (SQLException e) {
            System.err.println("Échec SELECT_BOOK : " + e.getMessage());
            return new SelectBookResponse(new ArrayList<>(), "Recherche indisponible.");
        }
    }
}
