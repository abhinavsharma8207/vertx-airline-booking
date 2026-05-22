package com.abhinav.airline.booking.web;

import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;

public class ResponseUtil {

    public static void json(RoutingContext ctx, int status, JsonObject body) {
        ctx.response()
                .setStatusCode(status)
                .putHeader("content-type", "application/json")
                .end(body == null ? "" : body.encode());
    }

    public static void ok(RoutingContext ctx, JsonObject body) { json(ctx, 200, body); }

    public static void created(RoutingContext ctx, JsonObject payload, String location) {
        if (location != null) ctx.response().putHeader("Location", location);
        ctx.response()
                .setStatusCode(201)
                .putHeader("Content-Type", "application/json")
                .end(payload.encode());
    }

    public static void noContent(RoutingContext ctx) {
        ctx.response().setStatusCode(204).end();
    }

    public static void error(RoutingContext ctx, int status, String message) {
        json(ctx, status, new JsonObject()
                .put("error", new JsonObject()
                        .put("status", status)
                        .put("message", message)));
    }
}
