package purchase.protocol;

import java.io.Serializable;

public final class CaddyRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Command {
        CANCEL_CADDY,
        PAY_CADDY
    }

    private final Command command;
    private final int clientId;

    public CaddyRequest(Command command, int clientId) {
        this.command = command;
        this.clientId = clientId;
    }

    public Command command() {
        return command;
    }

    public int clientId() {
        return clientId;
    }
}
