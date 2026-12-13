package purchase.protocol;

import java.io.Serializable;
import java.util.ArrayList;
import purchase.model.Book;

public final class SelectBookResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private final ArrayList<Book> books;
    private final String error;

    public SelectBookResponse(ArrayList<Book> books, String error) {
        this.books = books;
        this.error = error;
    }

    public ArrayList<Book> books() {
        return books;
    }

    public String error() {
        return error;
    }
}
