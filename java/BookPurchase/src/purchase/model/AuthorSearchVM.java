package purchase.model;

public final class AuthorSearchVM {
    private final Integer id;
    private final String lastName;
    private final String firstName;

    public AuthorSearchVM(Integer id, String lastName, String firstName) {
        this.id = id;
        this.lastName = lastName;
        this.firstName = firstName;
    }

    public Integer id() {
        return id;
    }

    public String lastName() {
        return lastName;
    }

    public String firstName() {
        return firstName;
    }
}
