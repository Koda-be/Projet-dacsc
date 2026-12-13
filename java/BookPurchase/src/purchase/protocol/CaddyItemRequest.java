package purchase.protocol;

import java.io.Serializable;

public final class CaddyItemRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Command {
        ADD_CADDY_ITEM,
        DEL_CADDY_ITEM
    }

    private final Command command;
    private final int clientId;
    private final int bookId;
    private final int quantity;

    public CaddyItemRequest(Command command, int clientId, int bookId, int quantity) {
        this.command = command;
        this.clientId = clientId;
        this.bookId = bookId;
        this.quantity = quantity;
    }

    public Command command() {
        return command;
    }

    public int clientId() {
        return clientId;
    }

    public int bookId() {
        return bookId;
    }

    public int quantity() {
        return quantity;
    }
}
