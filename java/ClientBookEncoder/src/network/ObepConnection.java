package network;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketException;
import java.util.Objects;

/** One TCP connection, with at most one OBEP exchange in progress. */
public final class ObepConnection implements AutoCloseable {
    private final Socket socket;

    public ObepConnection(String host, int port, int connectTimeoutMillis, int readTimeoutMillis)
            throws IOException {
        if (connectTimeoutMillis <= 0 || readTimeoutMillis <= 0) {
            throw new IllegalArgumentException("OBEP timeouts must be positive");
        }
        InetSocketAddress address = new InetSocketAddress(host, port);
        socket = new Socket();
        try {
            socket.setSoTimeout(readTimeoutMillis);
            socket.connect(address, connectTimeoutMillis);
        } catch (IOException | RuntimeException e) {
            closeAfterFailure(e);
            throw e;
        }
    }

    public synchronized ObepFrame.Response exchange(ObepFrame.Command command, String body) throws IOException {
        if (socket.isClosed()) {
            throw new SocketException("OBEP connection is closed");
        }
        byte[] request = ObepFrame.encodeRequest(Objects.requireNonNull(command), Objects.requireNonNull(body));
        try {
            socket.getOutputStream().write(request);
            return ObepFrame.readResponse(socket.getInputStream(), command);
        } catch (IOException e) {
            // A partial exchange can leave the stream between frame boundaries.
            closeAfterFailure(e);
            throw e;
        }
    }

    /** Closing from another thread also unblocks an exchange waiting on the socket. */
    @Override
    public void close() throws IOException {
        socket.close();
    }

    private void closeAfterFailure(Exception failure) {
        try {
            close();
        } catch (IOException e) {
            failure.addSuppressed(e);
        }
    }
}
