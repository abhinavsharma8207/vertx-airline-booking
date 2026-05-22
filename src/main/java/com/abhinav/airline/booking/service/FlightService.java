package com.abhinav.airline.booking.service;

import com.abhinav.airline.booking.model.Flight;
import io.vertx.core.Future;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface FlightService {
    Future<Long> create(Flight f);
    Future<Optional<Flight>> getById(long id);
    Future<List<Flight>> searchByRoute(String from, String to);
    Future<Boolean> update(long id, Flight f);
    Future<Boolean> delete(long id);

    // extras if you need them
    Future<Boolean> updateStatus(long id, String status);
    Future<Boolean> changeAvailableSeats(long id, int delta);
    Future<List<Flight>> search(String from, String to, LocalDateTime depFrom, LocalDateTime depTo);
}
