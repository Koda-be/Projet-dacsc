package purchase.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;

abstract class CatalogDAO<T> {
    private final Connection connection;
    private final String table;
    private final String columns;

    CatalogDAO(Connection connection, String table, String columns) {
        this.connection = connection;
        this.table = table;
        this.columns = columns;
    }

    public T findById(int id) throws SQLException {
        ArrayList<T> rows = read("SELECT * FROM " + table + " WHERE id = ?", id);
        return rows.isEmpty() ? null : rows.getFirst();
    }

    public int insert(T entity) throws SQLException {
        String[] placeholders = new String[columns.split(", ").length];
        Arrays.fill(placeholders, "?");
        String sql = "INSERT INTO " + table + " (" + columns + ") VALUES ("
                + String.join(", ", placeholders) + ")";
        synchronized (connection) {
            try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                bind(statement, values(entity));
                statement.executeUpdate();
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("Identifiant généré introuvable.");
                    }
                    return keys.getInt(1);
                }
            }
        }
    }

    public boolean update(T entity) throws SQLException {
        String assignments = String.join(" = ?, ", columns.split(", ")) + " = ?";
        Object[] values = values(entity);
        Object[] parameters = Arrays.copyOf(values, values.length + 1);
        parameters[values.length] = id(entity);
        return change("UPDATE " + table + " SET " + assignments + " WHERE id = ?", parameters);
    }

    public boolean delete(int id) throws SQLException {
        return change("DELETE FROM " + table + " WHERE id = ?", id);
    }

    private boolean change(String sql, Object... parameters) throws SQLException {
        synchronized (connection) {
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                bind(statement, parameters);
                return statement.executeUpdate() == 1;
            }
        }
    }

    ArrayList<T> read(String sql, Object... parameters) throws SQLException {
        synchronized (connection) {
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                bind(statement, parameters);
                try (ResultSet result = statement.executeQuery()) {
                    ArrayList<T> rows = new ArrayList<>();
                    while (result.next()) {
                        rows.add(map(result));
                    }
                    return rows;
                }
            }
        }
    }

    private static void bind(PreparedStatement statement, Object[] parameters) throws SQLException {
        for (int i = 0; i < parameters.length; i++) {
            statement.setObject(i + 1, parameters[i]);
        }
    }

    abstract T map(ResultSet result) throws SQLException;

    abstract Object[] values(T entity);

    abstract int id(T entity);
}
