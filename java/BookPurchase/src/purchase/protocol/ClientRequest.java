package purchase.protocol;

import java.io.Serializable;

public final class ClientRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String lastName;
    private final String firstName;
    private final boolean newClient;

    public ClientRequest(String lastName, String firstName, boolean newClient) {
        this.lastName = lastName;
        this.firstName = firstName;
        this.newClient = newClient;
    }

    public String lastName() {
        return lastName;
    }

    public String firstName() {
        return firstName;
    }

    public boolean newClient() {
        return newClient;
    }
}
