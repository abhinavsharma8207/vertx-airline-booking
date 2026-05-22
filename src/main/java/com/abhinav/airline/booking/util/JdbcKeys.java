package com.abhinav.airline.booking.util;

import io.vertx.jdbcclient.JDBCPool;
import io.vertx.sqlclient.Row;
import io.vertx.sqlclient.RowSet;

public final class JdbcKeys {
    private JdbcKeys() {}

    public static Long generatedId(RowSet<Row> rows) {
        Object prop = rows.property(JDBCPool.GENERATED_KEYS);

        // Normalize to a Row (some drivers give RowSet<Row>, some a single Row)
        Row keyRow = null;
        if (prop instanceof RowSet<?> rs && rs.size() > 0) {
            keyRow = (Row) rs.iterator().next();
        } else if (prop instanceof Row r) {
            keyRow = r;
        }

        if (keyRow == null) {
            throw new IllegalStateException("No generated key returned by JDBC driver");
        }

        // 1) Prefer a column named ID (case-insensitive)
        for (int i = 0; i < keyRow.size(); i++) {
            String col = keyRow.getColumnName(i);
            if (col != null && col.equalsIgnoreCase("id")) {
                Object v = keyRow.getValue(i);
                if (v instanceof Number n) return n.longValue();
                if (v != null) return Long.parseLong(v.toString());
            }
        }

        // 2) Otherwise, pick the first numeric column
        for (int i = 0; i < keyRow.size(); i++) {
            Object v = keyRow.getValue(i);
            if (v instanceof Number n) {
                return n.longValue();
            }
            // sometimes the driver returns numeric as string – try parsing
            if (v instanceof CharSequence cs) {
                String s = cs.toString();
                if (s.matches("^-?\\d+$")) {
                    return Long.parseLong(s);
                }
            }
        }

        // 3) If we got here, the driver didn’t return a numeric key
        throw new IllegalStateException("Generated keys contained no numeric ID; columns: "
                                        + java.util.stream.IntStream.range(0, keyRow.size())
                                                .mapToObj(keyRow::getColumnName)
                                                .reduce((a,b) -> a + "," + b).orElse("<none>"));
    }
}
