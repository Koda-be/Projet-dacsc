package purchase.model;

import java.io.Serializable;
import java.time.LocalDate;

public final class Author implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private final String lastName;
    private final String firstName;
    private final LocalDate birthDate;

    public Author(int id, String lastName, String firstName, LocalDate birthDate) {
        this.id = id;
        this.lastName = lastName;
        this.firstName = firstName;
        this.birthDate = birthDate;
    }

    public int id() {
        return id;
    }

    public String lastName() {
        return lastName;
    }

    public String firstName() {
        return firstName;
    }

    public LocalDate birthDate() {
        return birthDate;
    }
}
