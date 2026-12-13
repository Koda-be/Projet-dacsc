package purchase.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import purchase.model.Book;
import purchase.model.BookSearchVM;

public final class BookDAO extends CatalogDAO<Book> {
    public BookDAO(Connection connection) {
        super(connection, "books", "author_id, subject_id, title, isbn, page_count, stock_quantity, price, publish_year");
    }

    public ArrayList<Book> search(BookSearchVM criteria) throws SQLException {
        Query query = new Query("SELECT b.* FROM books b JOIN authors a ON b.author_id = a.id "
                + "JOIN subjects s ON b.subject_id = s.id WHERE 1 = 1");
        query.filter("b.id =", criteria.id());
        query.contains("b.title", criteria.title());
        query.contains("a.last_name", criteria.authorLastName());
        query.contains("a.first_name", criteria.authorFirstName());
        query.contains("s.name", criteria.subjectName());
        query.filter("b.price <", criteria.maxPrice());
        return read(query.sql + " ORDER BY b.id", query.parameters.toArray());
    }

    @Override
    Book map(ResultSet row) throws SQLException {
        return new Book(row.getInt("id"),
                row.getInt("author_id"),
                row.getInt("subject_id"),
                row.getString("title"),
                row.getString("isbn"),
                row.getInt("page_count"),
                row.getInt("stock_quantity"),
                row.getBigDecimal("price"),
                row.getInt("publish_year"));
    }

    @Override
    Object[] values(Book entity) {
        return new Object[]{entity.authorId(), entity.subjectId(), entity.title(), entity.isbn(), entity.pageCount(), entity.stockQuantity(), entity.price(), entity.publishYear()};
    }

    @Override
    int id(Book entity) {
        return entity.id();
    }
}
