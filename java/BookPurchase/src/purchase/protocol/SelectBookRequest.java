package purchase.protocol;

import java.io.Serializable;
import purchase.model.BookSearchVM;

public final class SelectBookRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private final BookSearchVM criteria;

    public SelectBookRequest(BookSearchVM criteria) {
        this.criteria = criteria;
    }

    public BookSearchVM criteria() {
        return criteria;
    }
}
