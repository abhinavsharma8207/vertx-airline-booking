package com.abhinav.airline.booking.service.impl;

import com.abhinav.airline.booking.model.Flight;
import com.abhinav.airline.booking.service.FlightService;
import com.abhinav.airline.booking.service.DatabaseService;
import io.vertx.core.Future;
import io.vertx.jdbcclient.JDBCPool;
import io.vertx.sqlclient.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FlightServiceImpl implements FlightService {

    private final Pool pool;

    public FlightServiceImpl(DatabaseService db) {
        this.pool = db.pool();
    }

    private static Flight map(Row r) {
        Flight f = new Flight();
        f.setId(r.getLong("id"));
        f.setFlightNumber(r.getString("flight_number"));
        f.setAirlineId(r.getLong("airline_id"));
        f.setDepartureAirport(r.getString("departure_airport"));
        f.setArrivalAirport(r.getString("arrival_airport"));
        f.setDepartureTime(r.getLocalDateTime("departure_time"));
        f.setArrivalTime(r.getLocalDateTime("arrival_time"));
        f.setAvailableSeats(r.getInteger("available_seats"));
        f.setTotalSeats(r.getInteger("total_seats"));
        var price = r.getBigDecimal("price");
        f.setPrice(price != null ? price.doubleValue() : null);
        f.setStatus(r.getString("status"));
        return f;
    }

    @Override
    public Future<Long> create(Flight f) {
        String insert = """
      INSERT INTO flights
        (flight_number, airline_id, departure_airport, arrival_airport,
         departure_time, arrival_time, available_seats, total_seats, price, status)
      VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
      """;
        return pool
                .preparedQuery(insert)
                .execute(Tuple.of(
                        f.getFlightNumber(), f.getAirlineId(),
                        f.getDepartureAirport(), f.getArrivalAirport(),
                        f.getDepartureTime(), f.getArrivalTime(),
                        f.getAvailableSeats(), f.getTotalSeats(),
                        f.getPrice(), f.getStatus() != null ? f.getStatus() : "SCHEDULED"
                ))
                .map(com.abhinav.airline.booking.util.JdbcKeys::generatedId);
    }

    @Override
    public Future<Optional<Flight>> getById(long id) {
        String sql = """
      SELECT
        id                 AS "id",
        flight_number      AS "flight_number",
        airline_id         AS "airline_id",
        departure_airport  AS "departure_airport",
        arrival_airport    AS "arrival_airport",
        departure_time     AS "departure_time",
        arrival_time       AS "arrival_time",
        available_seats    AS "available_seats",
        total_seats        AS "total_seats",
        price              AS "price",
        status             AS "status"
      FROM flights
      WHERE id = ?
      """;
        return pool.preparedQuery(sql).execute(Tuple.of(id))
                .map(rs -> rs.size() == 0 ? Optional.empty() : Optional.of(map(rs.iterator().next())));
    }

    @Override
    public Future<List<Flight>> searchByRoute(String from, String to) {
        String sql = """
      SELECT
        id                 AS "id",
        flight_number      AS "flight_number",
        airline_id         AS "airline_id",
        departure_airport  AS "departure_airport",
        arrival_airport    AS "arrival_airport",
        departure_time     AS "departure_time",
        arrival_time       AS "arrival_time",
        available_seats    AS "available_seats",
        total_seats        AS "total_seats",
        price              AS "price",
        status             AS "status"
      FROM flights
      WHERE departure_airport = ? AND arrival_airport = ?
      ORDER BY departure_time
      """;
        return pool.preparedQuery(sql).execute(Tuple.of(from, to)).map(rows -> {
            List<Flight> out = new ArrayList<>();
            for (Row r : rows) out.add(map(r));
            return out;
        });
    }

    @Override
    public Future<Boolean> update(long id, Flight f) {
        String sql = """
      UPDATE flights SET
        flight_number=?, airline_id=?, departure_airport=?, arrival_airport=?,
        departure_time=?, arrival_time=?, available_seats=?, total_seats=?, price=?, status=?
      WHERE id=?
      """;
        Tuple args = Tuple.of(
                f.getFlightNumber(), f.getAirlineId(), f.getDepartureAirport(), f.getArrivalAirport(),
                f.getDepartureTime(), f.getArrivalTime(), f.getAvailableSeats(), f.getTotalSeats(),
                f.getPrice(), f.getStatus(), id
        );
        return pool.preparedQuery(sql).execute(args).map(r -> r.rowCount() > 0);
    }

    @Override
    public Future<Boolean> delete(long id) {
        return pool.preparedQuery("DELETE FROM flights WHERE id=?")
                .execute(Tuple.of(id))
                .map(r -> r.rowCount() > 0);
    }

    @Override
    public Future<Boolean> updateStatus(long id, String status) {
        return pool.preparedQuery("UPDATE flights SET status=? WHERE id=?")
                .execute(Tuple.of(status, id))
                .map(r -> r.rowCount() > 0);
    }

    @Override
    public Future<Boolean> changeAvailableSeats(long id, int delta) {
        String sql = """
      UPDATE flights
      SET available_seats = available_seats + ?
      WHERE id = ?
        AND available_seats + ? >= 0
        AND available_seats + ? <= total_seats
      """;
        return pool.preparedQuery(sql).execute(Tuple.of(delta, id, delta, delta))
                .map(r -> r.rowCount() > 0);
    }

    @Override
    public Future<List<Flight>> search(String from, String to,
                                       java.time.LocalDateTime depFrom,
                                       java.time.LocalDateTime depTo) {
        String sql = """
      SELECT
        id                 AS "id",
        flight_number      AS "flight_number",
        airline_id         AS "airline_id",
        departure_airport  AS "departure_airport",
        arrival_airport    AS "arrival_airport",
        departure_time     AS "departure_time",
        arrival_time       AS "arrival_time",
        available_seats    AS "available_seats",
        total_seats        AS "total_seats",
        price              AS "price",
        status             AS "status"
      FROM flights
      WHERE departure_airport = ?
        AND arrival_airport = ?
        AND departure_time BETWEEN ? AND ?
      ORDER BY departure_time
      """;
        return pool.preparedQuery(sql).execute(Tuple.of(from, to, depFrom, depTo)).map(rows -> {
            List<Flight> out = new ArrayList<>();
            for (Row r : rows) out.add(map(r));
            return out;
        });
    }
}
