package purchase.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import purchase.model.Client;

public final class ClientDAO extends CatalogDAO<Client> {
    public ClientDAO(Connection connection) {
        super(connection, "clients", "last_name, first_name");
    }

    public Integer findOrCreate(String lastName, String firstName, boolean newClient) throws SQLException {
        // Keep the lookup and a possible insert together on the shared connection.
        synchronized (connection) {
            var matches = read("SELECT * FROM clients WHERE last_name = ? AND first_name = ?",
                    lastName, firstName);
            if (!matches.isEmpty()) {
                return matches.getFirst().id();
            }
            if (newClient) {
                return insert(new Client(0, lastName, firstName));
            }
            return null;
        }
    }

    @Override
    Client map(ResultSet row) throws SQLException {
        return new Client(row.getInt("id"), row.getString("last_name"), row.getString("first_name"));
    }

    @Override
    Object[] values(Client client) {
        return new Object[]{client.lastName(), client.firstName()};
    }

    @Override
    int id(Client client) {
        return client.id();
    }
}
