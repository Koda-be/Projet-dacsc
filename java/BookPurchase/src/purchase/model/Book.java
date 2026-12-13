package purchase.model;

import java.io.Serializable;
import java.math.BigDecimal;

public final class Book implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private final int authorId;
    private final int subjectId;
    private final String title;
    private final String isbn;
    private final int pageCount;
    private final int stockQuantity;
    private final BigDecimal price;
    private final int publishYear;

    public Book(int id, int authorId, int subjectId, String title, String isbn,
            int pageCount, int stockQuantity, BigDecimal price, int publishYear) {
        this.id = id;
        this.authorId = authorId;
        this.subjectId = subjectId;
        this.title = title;
        this.isbn = isbn;
        this.pageCount = pageCount;
        this.stockQuantity = stockQuantity;
        this.price = price;
        this.publishYear = publishYear;
    }

    public int id() {
        return id;
    }

    public int authorId() {
        return authorId;
    }

    public int subjectId() {
        return subjectId;
    }

    public String title() {
        return title;
    }

    public String isbn() {
        return isbn;
    }

    public int pageCount() {
        return pageCount;
    }

    public int stockQuantity() {
        return stockQuantity;
    }

    public BigDecimal price() {
        return price;
    }

    public int publishYear() {
        return publishYear;
    }
}
