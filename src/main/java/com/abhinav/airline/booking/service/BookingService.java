package com.abhinav.airline.booking.service;

import com.abhinav.airline.booking.model.Booking;
import io.vertx.core.Future;

import java.util.List;
import java.util.Optional;

public interface BookingService {
    Future<Long> create(long passengerId, long flightId, String seatNumber); // sets status=CONFIRMED, totals from flight
    Future<Optional<Booking>> getById(long id);
    Future<List<Booking>> listByPassenger(long passengerId);
    Future<Boolean> cancel(long id); // hard delete per API doc

    // optional soft-cancel
    Future<Boolean> softCancel(long id);
}
