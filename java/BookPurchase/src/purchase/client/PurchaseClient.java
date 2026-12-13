package purchase.client;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import javax.swing.SwingUtilities;

public final class PurchaseClient {
    private final String host;
    private final int port;

    PurchaseClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    <T> T exchange(Object request, Class<T> responseType) throws IOException, ClassNotFoundException {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 4000);
            socket.setSoTimeout(8000);
            ObjectOutputStream output = new ObjectOutputStream(socket.getOutputStream());
            output.flush();
            ObjectInputStream input = new ObjectInputStream(socket.getInputStream());
            output.writeObject(request);
            output.flush();
            return responseType.cast(input.readObject());
        }
    }

    public static void main(String[] args) {
        if (args.length != 2 || args[0].isBlank()) {
            System.err.println("Usage : java purchase.client.PurchaseClient <hôte> <port>");
            return;
        }
        int port;
        try {
            port = Integer.parseInt(args[1]);
            if (port < 1 || port > 65535) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            System.err.println("Le port doit être compris entre 1 et 65535.");
            return;
        }
        PurchaseClient client = new PurchaseClient(args[0], port);
        SwingUtilities.invokeLater(() -> new PurchaseWindow(client).setVisible(true));
    }
}
