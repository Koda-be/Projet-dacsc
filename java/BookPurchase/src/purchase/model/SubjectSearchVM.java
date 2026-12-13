package purchase.model;

public final class SubjectSearchVM {
    private final Integer id;
    private final String name;

    public SubjectSearchVM(Integer id, String name) {
        this.id = id;
        this.name = name;
    }

    public Integer id() {
        return id;
    }

    public String name() {
        return name;
    }
}
