package com.abhinav.airline.booking.handler;

import com.abhinav.airline.booking.service.BookingService;
import com.abhinav.airline.booking.web.HttpException;
import com.abhinav.airline.booking.web.ResponseUtil;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;

import java.sql.SQLException;

import static com.abhinav.airline.booking.web.ResponseUtil.created;
import static com.abhinav.airline.booking.web.Validators.requireFields;

public class BookingHandler {

    private final BookingService service;

    public BookingHandler(BookingService service) {
        this.service = service;
    }

    // POST /bookings
    public void create(RoutingContext ctx) {
        JsonObject body = ctx.body().asJsonObject();
        if (body == null) throw HttpException.badRequest("Request body must be JSON");
        requireFields(body, "passengerId", "flightId", "seatNumber");

        Long passengerId = asLong(body.getValue("passengerId"));
        Long flightId    = asLong(body.getValue("flightId"));
        String seat      = body.getString("seatNumber", "").trim().toUpperCase();

        if (passengerId == null || passengerId <= 0 ||
            flightId == null || flightId <= 0 ||
            seat.isEmpty()) {
            throw HttpException.badRequest("Invalid passengerId/flightId/seatNumber");
        }

        service.create(passengerId, flightId, seat)
                .onSuccess(id -> created(ctx, new JsonObject().put("id", id), "/bookings/" + id))
                .onFailure(err -> {
                    // Map common failures to meaningful HTTP codes
                    String msg = String.valueOf(err.getMessage()).toLowerCase();

                    if (msg.contains("flight not found") || msg.contains("passenger not found")) {
                        ResponseUtil.error(ctx, 400, err.getMessage());          // bad request (bad FK)
                        return;
                    }
                    if (msg.contains("no seats") || msg.contains("sold out") || msg.contains("insufficient seats")) {
                        ResponseUtil.error(ctx, 409, err.getMessage());          // conflict (business rule)
                        return;
                    }
                    // Unique violations (seat already taken, duplicate booking ref, etc.)
                    if (err instanceof SQLException sqlEx && "23505".equals(sqlEx.getSQLState())) {
                        ResponseUtil.error(ctx, 409, "Booking conflict: " + sqlEx.getMessage());
                        return;
                    }

                    ResponseUtil.error(ctx, 500, err.getMessage());
                });
    }

    // GET /bookings/:id
    public void getOne(RoutingContext ctx) {
        Long id = safePathLong(ctx, "id");
        if (id == null || id <= 0) { ResponseUtil.error(ctx, 400, "Invalid id"); return; }

        service.getById(id)
                .onSuccess(opt -> {
                    if (opt.isEmpty()) { ctx.response().setStatusCode(404).end(); return; }
                    ctx.response()
                            .putHeader("Content-Type", "application/json")
                            .end(opt.get().toJson().encode());
                })
                .onFailure(ctx::fail);
    }

    // DELETE /bookings/:id
    public void cancel(RoutingContext ctx) {
        Long id = safePathLong(ctx, "id");
        if (id == null || id <= 0) { ResponseUtil.error(ctx, 400, "Invalid id"); return; }

        service.cancel(id)
                .onSuccess(ok -> ctx.response().setStatusCode(ok ? 204 : 404).end())
                .onFailure(ctx::fail);
    }

    // GET /passengers/:passengerId/bookings
    public void listByPassenger(RoutingContext ctx) {
        Long pid = safePathLong(ctx, "passengerId");
        if (pid == null || pid <= 0) { ResponseUtil.error(ctx, 400, "Invalid passengerId"); return; }

        service.listByPassenger(pid)
                .onSuccess(list -> {
                    JsonArray arr = new JsonArray();
                    list.forEach(b -> arr.add(b.toJson()));
                    ctx.response()
                            .putHeader("Content-Type", "application/json")
                            .end(arr.encode());
                })
                .onFailure(ctx::fail);
    }

    // --- helpers ---
    private static Long asLong(Object v) {
        if (v == null) return null;
        if (v instanceof Number n) return n.longValue();
        try { return Long.parseLong(v.toString()); }
        catch (Exception e) { return null; }
    }

    private static Long safePathLong(RoutingContext ctx, String name) {
        try { return Long.parseLong(ctx.pathParam(name)); }
        catch (Exception e) { return null; }
    }
}
