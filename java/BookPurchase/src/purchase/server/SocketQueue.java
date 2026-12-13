package purchase.server;

import java.net.Socket;
import java.util.LinkedList;

final class SocketQueue {
    private final LinkedList<Socket> sockets = new LinkedList<>();

    synchronized void add(Socket socket) {
        sockets.addLast(socket);
        notify();
    }

    synchronized Socket take() throws InterruptedException {
        while (sockets.isEmpty()) {
            wait();
        }
        return sockets.removeFirst();
    }
}
