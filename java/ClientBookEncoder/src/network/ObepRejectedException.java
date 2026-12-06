package network;

/** The server answered FAILURE without supplying a reason. */
public final class ObepRejectedException extends Exception {
    private static final long serialVersionUID = 1L;
    private final ObepFrame.Command command;

    ObepRejectedException(ObepFrame.Command command) {
        super(command + " was refused by the server");
        this.command = command;
    }

    public ObepFrame.Command command() {
        return command;
    }
}
