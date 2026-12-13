package purchase.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import purchase.model.Subject;
import purchase.model.SubjectSearchVM;

public final class SubjectDAO extends CatalogDAO<Subject> {
    public SubjectDAO(Connection connection) {
        super(connection, "subjects", "name");
    }

    public ArrayList<Subject> search(SubjectSearchVM criteria) throws SQLException {
        Query query = new Query("SELECT * FROM subjects WHERE 1 = 1");
        query.filter("id =", criteria.id());
        query.filter("name =", criteria.name());
        return read(query.sql + " ORDER BY id", query.parameters.toArray());
    }

    @Override
    Subject map(ResultSet row) throws SQLException {
        return new Subject(row.getInt("id"),
                row.getString("name"));
    }

    @Override
    Object[] values(Subject entity) {
        return new Object[]{entity.name()};
    }

    @Override
    int id(Subject entity) {
        return entity.id();
    }
}
