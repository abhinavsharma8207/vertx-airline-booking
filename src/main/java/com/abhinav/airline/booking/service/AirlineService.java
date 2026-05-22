package com.abhinav.airline.booking.service;

import com.abhinav.airline.booking.model.Airline;
import io.vertx.core.Future;

import java.util.List;
import java.util.Optional;

public interface AirlineService {
    Future<List<Airline>> listAll();
    Future<Long> create(Airline a);
    Future<Optional<Airline>> getById(long id);
    Future<Boolean> update(long id, Airline a);  // sets updated_at
    Future<Boolean> delete(long id);
}
