package com.abhinav.airline.booking.handler;

import com.abhinav.airline.booking.model.Flight;
import com.abhinav.airline.booking.service.FlightService;
import com.abhinav.airline.booking.web.HttpException;
import com.abhinav.airline.booking.web.ResponseUtil;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

import static com.abhinav.airline.booking.web.HttpException.badRequest;
import static com.abhinav.airline.booking.web.ResponseUtil.created;
import static com.abhinav.airline.booking.web.ResponseUtil.ok;
import static com.abhinav.airline.booking.web.Validators.requireFields;
import static com.abhinav.airline.booking.web.Validators.requiredQuery;

public class FlightHandler {

    private final FlightService service;

    public FlightHandler(FlightService service) {
        this.service = service;
    }

    // GET /flights/:id
    public void getOne(RoutingContext ctx) {
        Long id = safePathLong(ctx, "id");
        if (id == null || id <= 0) { ResponseUtil.error(ctx, 400, "Invalid id"); return; }

        service.getById(id)
                .onSuccess(opt -> {
                    if (opt.isEmpty()) { ctx.response().setStatusCode(404).end(); return; }
                    ctx.response().putHeader("Content-Type", "application/json")
                            .end(opt.get().toJson().encode());
                })
                .onFailure(ctx::fail);
    }

    // GET /flights/search?from=DXB&to=JFK
    public void searchByRoute(RoutingContext ctx) {
        String from = requiredQuery(ctx, "from").trim().toUpperCase();
        String to   = requiredQuery(ctx, "to").trim().toUpperCase();

        if (from.isEmpty() || to.isEmpty()) {
            ResponseUtil.error(ctx, 400, "from/to must be non-empty");
            return;
        }

        service.searchByRoute(from, to)
                .onSuccess(list -> {
                    JsonArray arr = new JsonArray();
                    list.forEach(f -> arr.add(f.toJson()));
                    ok(ctx, new JsonObject().put("items", arr).put("count", arr.size()));
                })
                .onFailure(ctx::fail);
    }

    // POST /flights
    public void create(RoutingContext ctx) {
        JsonObject b = ctx.body().asJsonObject();
        if (b == null) throw badRequest("Request body must be JSON");

        requireFields(b,
                "flightNumber","airlineId","departureAirport","arrivalAirport",
                "departureTime","arrivalTime","totalSeats","availableSeats","price"
        );

        String flightNumber = b.getString("flightNumber").trim();
        Long airlineId = asLong(b.getValue("airlineId"));
        String depAirport = b.getString("departureAirport", "").trim().toUpperCase();
        String arrAirport = b.getString("arrivalAirport", "").trim().toUpperCase();

        if (flightNumber.isEmpty() || airlineId == null || airlineId <= 0 ||
            depAirport.isEmpty() || arrAirport.isEmpty()) {
            throw badRequest("Invalid flightNumber/airlineId/departureAirport/arrivalAirport");
        }

        LocalDateTime depTime = parseIsoDateTime(b.getString("departureTime"), "departureTime");
        LocalDateTime arrTime = parseIsoDateTime(b.getString("arrivalTime"), "arrivalTime");
        if (!arrTime.isAfter(depTime)) {
            throw badRequest("arrivalTime must be after departureTime");
        }

        Integer totalSeats = b.getInteger("totalSeats");
        Integer availableSeats = b.getInteger("availableSeats");
        if (totalSeats == null || totalSeats < 0 || availableSeats == null || availableSeats < 0 ||
            availableSeats > totalSeats) {
            throw badRequest("Seat counts invalid (available <= total, both >= 0)");
        }

        Double price = b.getDouble("price");
        if (price == null || price < 0) {
            throw badRequest("price must be >= 0");
        }

        Flight f = new Flight();
        f.setFlightNumber(flightNumber);
        f.setAirlineId(airlineId);
        f.setDepartureAirport(depAirport);
        f.setArrivalAirport(arrAirport);
        f.setDepartureTime(depTime);
        f.setArrivalTime(arrTime);
        f.setTotalSeats(totalSeats);
        f.setAvailableSeats(availableSeats);
        f.setPrice(price);
        f.setStatus("SCHEDULED");

        service.create(f)
                .onSuccess(id -> created(ctx, new JsonObject().put("id", id), "/flights/" + id))
                .onFailure(err -> {
                    // If your service throws specific messages for FK/unique violations, map here:
                    String msg = String.valueOf(err.getMessage()).toLowerCase();
                    if (msg.contains("airline") && msg.contains("not found")) {
                        ResponseUtil.error(ctx, 400, err.getMessage());
                    } else {
                        ResponseUtil.error(ctx, 500, err.getMessage());
                    }
                });
    }

    // --- helpers ---
    private static Long asLong(Object v) {
        if (v == null) return null;
        if (v instanceof Number n) return n.longValue();
        try { return Long.parseLong(v.toString()); }
        catch (Exception e) { return null; }
    }

    private static LocalDateTime parseIsoDateTime(String raw, String field) {
        try { return LocalDateTime.parse(raw); }
        catch (DateTimeParseException e) {
            throw badRequest("Invalid ISO-8601 datetime for " + field + ": " + raw);
        }
    }

    private static Long safePathLong(RoutingContext ctx, String name) {
        try { return Long.parseLong(ctx.pathParam(name)); }
        catch (Exception e) { return null; }
    }
}
