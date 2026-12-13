package purchase.model;

public final class Client {
    public static final int MAX_NAME_LENGTH = 50;

    private final int id;
    private final String lastName;
    private final String firstName;

    public Client(int id, String lastName, String firstName) {
        this.id = id;
        this.lastName = lastName;
        this.firstName = firstName;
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
}
