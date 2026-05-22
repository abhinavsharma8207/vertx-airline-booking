package com.abhinav.airline.booking.service.impl;

import com.abhinav.airline.booking.model.Airline;
import com.abhinav.airline.booking.service.AirlineService;
import com.abhinav.airline.booking.service.DatabaseService;
import io.vertx.core.Future;
import io.vertx.jdbcclient.JDBCPool;
import io.vertx.sqlclient.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AirlineServiceImpl implements AirlineService {

    private final Pool pool;          // for selects/updates/deletes
      // for inserts (generated keys)

    public AirlineServiceImpl(DatabaseService db) {
        this.pool = db.pool();
    }

    private static Airline map(Row r) {
        Airline a = new Airline();
        a.setId(r.getLong("id"));
        a.setCode(r.getString("code"));
        a.setName(r.getString("name"));
        a.setCountry(r.getString("country"));
        a.setCreatedAt(r.getLocalDateTime("created_at"));
        a.setUpdatedAt(r.getLocalDateTime("updated_at"));
        return a;
    }

    @Override
    public Future<List<Airline>> listAll() {
        String sql = """
      SELECT
        id          AS "id",
        code        AS "code",
        name        AS "name",
        country     AS "country",
        created_at  AS "created_at",
        updated_at  AS "updated_at"
      FROM airlines
      ORDER BY id
      """;
        return pool.query(sql).execute().map(rows -> {
            List<Airline> out = new ArrayList<>();
            for (Row r : rows) out.add(map(r));
            return out;
        });
    }

    @Override
    public Future<Long> create(Airline a) {
        String insert = """
      INSERT INTO airlines (code, name, country)
      VALUES (?, ?, ?)
      """;
        return pool
                .preparedQuery(insert)
                .execute(Tuple.of(a.getCode(), a.getName(), a.getCountry()))
                .map(com.abhinav.airline.booking.util.JdbcKeys::generatedId);
    }

    @Override
    public Future<Optional<Airline>> getById(long id) {
        String sql = """
      SELECT
        id          AS "id",
        code        AS "code",
        name        AS "name",
        country     AS "country",
        created_at  AS "created_at",
        updated_at  AS "updated_at"
      FROM airlines
      WHERE id = ?
      """;
        return pool.preparedQuery(sql).execute(Tuple.of(id))
                .map(rs -> rs.size() == 0 ? Optional.empty() : Optional.of(map(rs.iterator().next())));
    }

    @Override
    public Future<Boolean> update(long id, Airline a) {
        String sql = """
      UPDATE airlines
         SET code = ?, name = ?, country = ?, updated_at = CURRENT_TIMESTAMP
       WHERE id = ?
      """;
        return pool.preparedQuery(sql)
                .execute(Tuple.of(a.getCode(), a.getName(), a.getCountry(), id))
                .map(r -> r.rowCount() > 0);
    }

    @Override
    public Future<Boolean> delete(long id) {
        return pool.preparedQuery("DELETE FROM airlines WHERE id = ?")
                .execute(Tuple.of(id))
                .map(r -> r.rowCount() > 0);
    }
}
