package purchase.protocol;

import java.io.Serializable;

public final class ClientResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Integer clientId;
    private final String error;

    public ClientResponse(Integer clientId, String error) {
        this.clientId = clientId;
        this.error = error;
    }

    public Integer clientId() {
        return clientId;
    }

    public String error() {
        return error;
    }
}
