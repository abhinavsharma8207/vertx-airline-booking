package com.abhinav.airline.booking.handler;

import com.abhinav.airline.booking.model.Passenger;
import com.abhinav.airline.booking.service.PassengerService;
import com.abhinav.airline.booking.web.HttpException;
import com.abhinav.airline.booking.web.ResponseUtil;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;

import static com.abhinav.airline.booking.web.ResponseUtil.created;
import static com.abhinav.airline.booking.web.ResponseUtil.ok;
import static com.abhinav.airline.booking.web.Validators.parseDate;
import static com.abhinav.airline.booking.web.Validators.requireFields;

public class PassengerHandler {

    private final PassengerService service;

    public PassengerHandler(PassengerService service) {
        this.service = service;
    }

    // POST /passengers
    public void create(RoutingContext ctx) {
        JsonObject b = ctx.body().asJsonObject();
        if (b == null) throw HttpException.badRequest("Request body must be JSON");

        requireFields(b, "firstName", "lastName", "email");

        String first = b.getString("firstName", "").trim();
        String last  = b.getString("lastName", "").trim();
        String email = b.getString("email", "").trim();

        if (first.isEmpty() || last.isEmpty() || email.isEmpty()) {
            throw HttpException.badRequest("firstName, lastName and email must be non-empty");
        }
        // Light email sanity check (keep it simple for the assessment)
        if (!email.contains("@") || email.startsWith("@") || email.endsWith("@")) {
            throw HttpException.badRequest("email is invalid");
        }

        Passenger p = new Passenger();
        p.setFirstName(first);
        p.setLastName(last);
        p.setEmail(email);
        p.setPhone(b.getString("phone"));
        p.setPassportNumber(b.getString("passportNumber"));
        String dob = b.getString("dateOfBirth");
        if (dob != null && !dob.isBlank()) {
            p.setDateOfBirth(parseDate(dob, "dateOfBirth")); // expects yyyy-MM-dd
        }

        service.create(p)
                .onSuccess(id -> created(ctx, new JsonObject().put("id", id), "/passengers/" + id))
                .onFailure(ctx::fail);
    }

    // GET /passengers (optional helper)
    public void listAll(RoutingContext ctx) {
        service.listAll()
                .onSuccess(list -> {
                    JsonArray arr = new JsonArray();
                    list.forEach(p -> arr.add(p.toJson()));
                    ok(ctx, new JsonObject().put("items", arr).put("count", arr.size()));
                })
                .onFailure(ctx::fail);
    }

    // GET /passengers/:id (optional helper)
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

    // --- helpers ---
    private static Long safePathLong(RoutingContext ctx, String name) {
        try { return Long.parseLong(ctx.pathParam(name)); }
        catch (Exception e) { return null; }
    }
}
