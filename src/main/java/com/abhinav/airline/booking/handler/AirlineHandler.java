package com.abhinav.airline.booking.handler;

import com.abhinav.airline.booking.model.Airline;
import com.abhinav.airline.booking.service.AirlineService;
import com.abhinav.airline.booking.web.HttpException;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;

import java.sql.SQLException;

import static com.abhinav.airline.booking.web.ResponseUtil.created;
import static com.abhinav.airline.booking.web.Validators.requireFields;

public class AirlineHandler {

    private final AirlineService service;

    public AirlineHandler(AirlineService service) {
        this.service = service;
    }

    public void listAll(RoutingContext ctx) {
        service.listAll()
                .onSuccess(list -> {
                    JsonArray arr = new JsonArray();
                    list.forEach(a -> arr.add(a.toJson()));
                    ctx.response()
                            .putHeader("Content-Type", "application/json")
                            .end(arr.encode());
                })
                .onFailure(ctx::fail);
    }

    public void create(RoutingContext ctx) {
        JsonObject body = ctx.body().asJsonObject();
        if (body == null) throw HttpException.badRequest("Request body must be JSON");
        requireFields(body, "code", "name", "country");

        // normalize/validate
        String code = body.getString("code", "").trim().toUpperCase();
        String name = body.getString("name", "").trim();
        String country = body.getString("country", "").trim();

        if (code.isEmpty() || name.isEmpty() || country.isEmpty()) {
            throw HttpException.badRequest("code, name and country must be non-empty");
        }
        if (code.length() > 10) {
            throw HttpException.badRequest("code must be <= 10 chars");
        }

        Airline a = new Airline();
                a.setCode(code);
                a.setName(name);
                a.setCountry(country);

        service.create(a)
                .onSuccess(id -> {
                    // 201 + Location + { "id": ... }
                    created(ctx, new JsonObject().put("id", id),
                            "/airlines/" + id);
                })
                .onFailure(err -> {
                    // Translate common DB conflicts (H2 uses SQLState 23505 for unique violation)
                    if (err instanceof SQLException sqlEx && "23505".equals(sqlEx.getSQLState())) {
                        ctx.fail(HttpException.conflict("Airline code already exists: " + code));
                    } else {
                        ctx.fail(err);
                    }
                });
    }
}
