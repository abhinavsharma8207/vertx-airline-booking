package com.abhinav.airline.booking.service;

import com.abhinav.airline.booking.model.Passenger;
import io.vertx.core.Future;

import java.util.List;
import java.util.Optional;

public interface PassengerService {
    Future<Long> create(Passenger p);
    Future<List<Passenger>> listAll();
    Future<Optional<Passenger>> getById(long id);
    Future<Boolean> update(long id, Passenger p);
    Future<Boolean> delete(long id);
}
