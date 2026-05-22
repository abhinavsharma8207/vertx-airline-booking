package com.abhinav.airline.booking.service.impl;

import com.abhinav.airline.booking.model.Booking;
import com.abhinav.airline.booking.service.BookingService;
import com.abhinav.airline.booking.service.DatabaseService;
import io.vertx.core.Future;
import io.vertx.jdbcclient.JDBCPool;
import io.vertx.sqlclient.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookingServiceImpl implements BookingService {

    private final Pool pool;


    public BookingServiceImpl(DatabaseService db) {
        this.pool = db.pool();
    }

    private static Booking map(Row r) {
        Booking b = new Booking();
        b.setId(r.getLong("id"));
        b.setBookingReference(r.getString("booking_reference"));
        b.setPassengerId(r.getLong("passenger_id"));
        b.setFlightId(r.getLong("flight_id"));
        b.setSeatNumber(r.getString("seat_number"));
        b.setStatus(r.getString("status"));
        var amount = r.getBigDecimal("total_amount");
        b.setTotalAmount(amount != null ? amount.doubleValue() : null);
        b.setBookingDate(r.getLocalDateTime("booking_date"));
        b.setCreatedAt(r.getLocalDateTime("created_at"));
        b.setUpdatedAt(r.getLocalDateTime("updated_at"));
        return b;
    }

    private static String generateRef(String airlineCode, String flightNumber) {
        String ts = java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss")
                .format(java.time.LocalDateTime.now());
        String prefix = (airlineCode != null ? airlineCode : "BK") + (flightNumber != null ? flightNumber : "");
        prefix = prefix.replaceAll("\\W+", "").toUpperCase();
        String ref = prefix + ts;
        return ref.length() > 10 ? ref.substring(0, 10) : ref;
    }

    @Override
    public Future<Long> create(long passengerId, long flightId, String seatNumber) {
        // fetch flight price + airline code for reference generation
        String fetch = """
      SELECT
        f.price               AS "price",
        f.flight_number       AS "flight_number",
        a.code                AS "airline_code"
      FROM flights f
      JOIN airlines a ON a.id = f.airline_id
      WHERE f.id = ?
      """;

        String insert = """
      INSERT INTO bookings
        (booking_reference, passenger_id, flight_id, seat_number, status, total_amount)
      VALUES (?, ?, ?, ?, 'CONFIRMED', ?)
      """;

        return pool.preparedQuery(fetch).execute(Tuple.of(flightId)).compose(rs -> {
            if (rs.size() == 0) return Future.failedFuture("Flight not found");
            Row r = rs.iterator().next();
            var ref = generateRef(r.getString("airline_code"), r.getString("flight_number"));
            var price = r.getBigDecimal("price");
            return pool
                    .preparedQuery(insert)
                    .execute(Tuple.of(ref, passengerId, flightId, seatNumber, price))
                    .map(com.abhinav.airline.booking.util.JdbcKeys::generatedId);
        });
    }

    @Override
    public Future<Optional<Booking>> getById(long id) {
        String sql = """
      SELECT
        id                 AS "id",
        booking_reference  AS "booking_reference",
        passenger_id       AS "passenger_id",
        flight_id          AS "flight_id",
        booking_date       AS "booking_date",
        seat_number        AS "seat_number",
        status             AS "status",
        total_amount       AS "total_amount",
        created_at         AS "created_at",
        updated_at         AS "updated_at"
      FROM bookings
      WHERE id = ?
      """;
        return pool.preparedQuery(sql).execute(Tuple.of(id))
                .map(rs -> rs.size() == 0 ? Optional.empty() : Optional.of(map(rs.iterator().next())));
    }

    @Override
    public Future<List<Booking>> listByPassenger(long passengerId) {
        String sql = """
      SELECT
        id                 AS "id",
        booking_reference  AS "booking_reference",
        passenger_id       AS "passenger_id",
        flight_id          AS "flight_id",
        booking_date       AS "booking_date",
        seat_number        AS "seat_number",
        status             AS "status",
        total_amount       AS "total_amount",
        created_at         AS "created_at",
        updated_at         AS "updated_at"
      FROM bookings
      WHERE passenger_id = ?
      ORDER BY booking_date DESC
      """;
        return pool.preparedQuery(sql).execute(Tuple.of(passengerId)).map(rows -> {
            List<Booking> out = new ArrayList<>();
            for (Row r : rows) out.add(map(r));
            return out;
        });
    }

    @Override
    public Future<Boolean> cancel(long id) {
        return pool.preparedQuery("DELETE FROM bookings WHERE id = ?")
                .execute(Tuple.of(id))
                .map(r -> r.rowCount() > 0);
    }

    @Override
    public Future<Boolean> softCancel(long id) {
        String sql = """
      UPDATE bookings
         SET status = 'CANCELLED',
             updated_at = CURRENT_TIMESTAMP
       WHERE id = ?
      """;
        return pool.preparedQuery(sql).execute(Tuple.of(id)).map(r -> r.rowCount() > 0);
    }
}
