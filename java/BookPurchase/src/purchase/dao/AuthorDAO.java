package purchase.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import purchase.model.Author;
import purchase.model.AuthorSearchVM;

public final class AuthorDAO extends CatalogDAO<Author> {
    public AuthorDAO(Connection connection) {
        super(connection, "authors", "last_name, first_name, birth_date");
    }

    public ArrayList<Author> search(AuthorSearchVM criteria) throws SQLException {
        Query query = new Query("SELECT * FROM authors WHERE 1 = 1");
        query.filter("id =", criteria.id());
        query.contains("last_name", criteria.lastName());
        query.contains("first_name", criteria.firstName());
        return read(query.sql + " ORDER BY id", query.parameters.toArray());
    }

    @Override
    Author map(ResultSet row) throws SQLException {
        return new Author(row.getInt("id"),
                row.getString("last_name"),
                row.getString("first_name"),
                row.getObject("birth_date", java.time.LocalDate.class));
    }

    @Override
    Object[] values(Author entity) {
        return new Object[]{entity.lastName(), entity.firstName(), entity.birthDate()};
    }

    @Override
    int id(Author entity) {
        return entity.id();
    }
}
