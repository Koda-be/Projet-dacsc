package purchase.model;

import java.io.Serializable;
import java.math.BigDecimal;

public final class BookSearchVM implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Integer id;
    private final String title;
    private final String authorLastName;
    private final String authorFirstName;
    private final String subjectName;
    private final BigDecimal maxPrice;

    public BookSearchVM(Integer id, String title, String authorLastName,
            String authorFirstName, String subjectName, BigDecimal maxPrice) {
        this.id = id;
        this.title = title;
        this.authorLastName = authorLastName;
        this.authorFirstName = authorFirstName;
        this.subjectName = subjectName;
        this.maxPrice = maxPrice;
    }

    public Integer id() {
        return id;
    }

    public String title() {
        return title;
    }

    public String authorLastName() {
        return authorLastName;
    }

    public String authorFirstName() {
        return authorFirstName;
    }

    public String subjectName() {
        return subjectName;
    }

    public BigDecimal maxPrice() {
        return maxPrice;
    }
}
