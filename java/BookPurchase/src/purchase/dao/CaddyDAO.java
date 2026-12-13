package purchase.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class CaddyDAO {
    private final Connection connection;

    public CaddyDAO(Connection connection) {
        this.connection = connection;
    }

    public boolean changeQuantity(int clientId, int bookId, int change) throws SQLException {
        return inTransaction(() -> {
            Integer caddyId = findOpenCaddy(clientId);
            if (change > 0) {
                if (caddyId == null && findNumber("SELECT id FROM clients WHERE id = ?", clientId) == null) {
                    return false;
                }
                if (!reserve(bookId, change)) {
                    return false;
                }
                if (caddyId == null) {
                    caddyId = createCaddy(clientId);
                }
                addItem(caddyId, bookId, change);
            } else if (caddyId == null || !removeItem(caddyId, bookId, -change)) {
                return false;
            }

            updateAmount(caddyId);
            return true;
        });
    }

    public boolean cancel(int clientId) throws SQLException {
        return inTransaction(() -> {
            Integer caddyId = findOpenCaddy(clientId);
            if (caddyId == null) {
                return false;
            }
            update("UPDATE books b JOIN caddy_items i ON i.book_id = b.id"
                    + " SET b.stock_quantity = b.stock_quantity + i.quantity WHERE i.caddy_id = ?", caddyId);
            // The foreign key removes the item rows when their caddy is deleted.
            return update("DELETE FROM caddies WHERE id = ? AND payed = FALSE", caddyId) == 1;
        });
    }

    public boolean pay(int clientId) throws SQLException {
        return inTransaction(() -> {
            Integer caddyId = findOpenCaddy(clientId);
            return caddyId != null && update(
                    "UPDATE caddies SET payed = TRUE WHERE id = ? AND payed = FALSE"
                            + " AND EXISTS (SELECT 1 FROM caddy_items WHERE caddy_id = ?)", caddyId, caddyId) == 1;
        });
    }

    private boolean inTransaction(CaddyOperation operation) throws SQLException {
        synchronized (connection) {
            connection.setAutoCommit(false);
            boolean committed = false;
            try {
                if (!operation.execute()) {
                    return false;
                }
                connection.commit();
                committed = true;
                return true;
            } finally {
                if (!committed) {
                    connection.rollback();
                }
                connection.setAutoCommit(true);
            }
        }
    }

    @FunctionalInterface
    private interface CaddyOperation {
        boolean execute() throws SQLException;
    }

    private Integer findOpenCaddy(int clientId) throws SQLException {
        return findNumber("SELECT id FROM caddies WHERE client_id = ? AND payed = FALSE", clientId);
    }

    private int createCaddy(int clientId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO caddies (client_id) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, clientId);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Identifiant du panier introuvable.");
                }
                return keys.getInt(1);
            }
        }
    }

    private boolean reserve(int bookId, int quantity) throws SQLException {
        return update("UPDATE books SET stock_quantity = stock_quantity - ?"
                + " WHERE id = ? AND stock_quantity >= ?", quantity, bookId, quantity) == 1;
    }

    private void addItem(int caddyId, int bookId, int quantity) throws SQLException {
        update("INSERT INTO caddy_items (caddy_id, book_id, quantity) VALUES (?, ?, ?)"
                + " ON DUPLICATE KEY UPDATE quantity = quantity + ?", caddyId, bookId, quantity, quantity);
    }

    private boolean removeItem(int caddyId, int bookId, int quantity) throws SQLException {
        Integer inCaddy = findNumber(
                "SELECT quantity FROM caddy_items WHERE caddy_id = ? AND book_id = ?", caddyId, bookId);
        if (inCaddy == null || quantity > inCaddy) {
            return false;
        }
        if (quantity == inCaddy) {
            update("DELETE FROM caddy_items WHERE caddy_id = ? AND book_id = ?", caddyId, bookId);
        } else {
            update("UPDATE caddy_items SET quantity = quantity - ? WHERE caddy_id = ? AND book_id = ?",
                    quantity, caddyId, bookId);
        }
        update("UPDATE books SET stock_quantity = stock_quantity + ? WHERE id = ?", quantity, bookId);
        return true;
    }

    private void updateAmount(int caddyId) throws SQLException {
        update("UPDATE caddies SET amount = ("
                + "SELECT COALESCE(SUM(i.quantity * b.price), 0)"
                + " FROM caddy_items i JOIN books b ON b.id = i.book_id WHERE i.caddy_id = ?"
                + ") WHERE id = ?", caddyId, caddyId);
    }

    private Integer findNumber(String sql, int... parameters) throws SQLException {
        try (PreparedStatement statement = prepare(sql, parameters);
             ResultSet result = statement.executeQuery()) {
            return result.next() ? result.getInt(1) : null;
        }
    }

    private int update(String sql, int... parameters) throws SQLException {
        try (PreparedStatement statement = prepare(sql, parameters)) {
            return statement.executeUpdate();
        }
    }

    private PreparedStatement prepare(String sql, int... parameters) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(sql);
        try {
            for (int i = 0; i < parameters.length; i++) {
                statement.setInt(i + 1, parameters[i]);
            }
            return statement;
        } catch (SQLException e) {
            statement.close();
            throw e;
        }
    }
}
