package purchase.model;

import java.io.Serializable;

public final class Subject implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private final String name;

    public Subject(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int id() {
        return id;
    }

    public String name() {
        return name;
    }
}
