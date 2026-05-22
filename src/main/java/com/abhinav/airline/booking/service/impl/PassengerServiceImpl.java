package com.abhinav.airline.booking.service.impl;

import com.abhinav.airline.booking.model.Passenger;
import com.abhinav.airline.booking.service.PassengerService;
import com.abhinav.airline.booking.service.DatabaseService;
import io.vertx.core.Future;
import io.vertx.jdbcclient.JDBCPool;
import io.vertx.sqlclient.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PassengerServiceImpl implements PassengerService {

    private final Pool pool;

    public PassengerServiceImpl(DatabaseService db) {
        this.pool = db.pool();
    }

    private static Passenger map(Row r) {
        Passenger p = new Passenger();
        p.setId(r.getLong("id"));
        p.setFirstName(r.getString("first_name"));
        p.setLastName(r.getString("last_name"));
        p.setEmail(r.getString("email"));
        p.setPhone(r.getString("phone"));
        p.setPassportNumber(r.getString("passport_number"));
        p.setDateOfBirth(r.getLocalDate("date_of_birth"));
//        p.setCreatedAt(r.getLocalDateTime("created_at"));
//        p.setUpdatedAt(r.getLocalDateTime("updated_at"));
        return p;
    }

    @Override
    public Future<Long> create(Passenger p) {
        String insert = """
      INSERT INTO passengers (first_name, last_name, email, phone, passport_number, date_of_birth)
      VALUES (?, ?, ?, ?, ?, ?)
      """;
        Tuple args = Tuple.of(
                p.getFirstName(), p.getLastName(), p.getEmail(),
                p.getPhone(), p.getPassportNumber(), p.getDateOfBirth()
        );
        return pool
                .preparedQuery(insert)
                .execute(Tuple.of(p.getFirstName(), p.getLastName(), p.getEmail(),
                                p.getPhone(), p.getPassportNumber(), p.getDateOfBirth()))
                .map(com.abhinav.airline.booking.util.JdbcKeys::generatedId);
    }

    @Override
    public Future<List<Passenger>> listAll() {
        String sql = """
      SELECT
        id               AS "id",
        first_name       AS "first_name",
        last_name        AS "last_name",
        email            AS "email",
        phone            AS "phone",
        passport_number  AS "passport_number",
        date_of_birth    AS "date_of_birth",
        created_at       AS "created_at",
        updated_at       AS "updated_at"
      FROM passengers
      ORDER BY id
      """;
        return pool.query(sql).execute().map(rows -> {
            List<Passenger> out = new ArrayList<>();
            for (Row r : rows) out.add(map(r));
            return out;
        });
    }

    @Override
    public Future<Optional<Passenger>> getById(long id) {
        String sql = """
      SELECT
        id               AS "id",
        first_name       AS "first_name",
        last_name        AS "last_name",
        email            AS "email",
        phone            AS "phone",
        passport_number  AS "passport_number",
        date_of_birth    AS "date_of_birth",
        created_at       AS "created_at",
        updated_at       AS "updated_at"
      FROM passengers
      WHERE id = ?
      """;
        return pool.preparedQuery(sql).execute(Tuple.of(id))
                .map(rs -> rs.size() == 0 ? Optional.empty() : Optional.of(map(rs.iterator().next())));
    }

    @Override
    public Future<Boolean> update(long id, Passenger p) {
        String sql = """
      UPDATE passengers
         SET first_name = ?, last_name = ?, email = ?, phone = ?,
             passport_number = ?, date_of_birth = ?, updated_at = CURRENT_TIMESTAMP
       WHERE id = ?
      """;
        Tuple args = Tuple.of(
                p.getFirstName(), p.getLastName(), p.getEmail(), p.getPhone(),
                p.getPassportNumber(), p.getDateOfBirth(), id
        );
        return pool.preparedQuery(sql).execute(args).map(r -> r.rowCount() > 0);
    }

    @Override
    public Future<Boolean> delete(long id) {
        return pool.preparedQuery("DELETE FROM passengers WHERE id = ?")
                .execute(Tuple.of(id))
                .map(r -> r.rowCount() > 0);
    }
}
