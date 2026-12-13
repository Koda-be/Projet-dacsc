package purchase.dao;

import java.util.ArrayList;

final class Query {
    final StringBuilder sql;
    final ArrayList<Object> parameters = new ArrayList<>();

    Query(String select) {
        sql = new StringBuilder(select);
    }

    void filter(String expression, Object value) {
        if (value != null) {
            sql.append(" AND ").append(expression).append(" ?");
            parameters.add(value);
        }
    }

    void contains(String column, String value) {
        if (value != null && !value.isBlank()) {
            String escaped = value.replace("!", "!!").replace("%", "!%").replace("_", "!_");
            sql.append(" AND ").append(column).append(" LIKE ? ESCAPE '!'");
            parameters.add("%" + escaped + "%");
        }
    }
}
