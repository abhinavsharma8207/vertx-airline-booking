package com.abhinav.airline.booking.web;

import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class Validators {

    // Ensure all required JSON fields exist and are not null/empty (strings)
    public static void requireFields(JsonObject body, String... fields) {
        for (String f : fields) {
            if (!body.containsKey(f)) throw HttpException.badRequest("Missing field: " + f);
            Object v = body.getValue(f);
            if (v == null) throw HttpException.badRequest("Field cannot be null: " + f);
            if (v instanceof String s && s.isBlank()) throw HttpException.badRequest("Field cannot be blank: " + f);
        }
    }

    // Query param fetcher (required)
    public static String requiredQuery(RoutingContext ctx, String name) {
        List<String> values = ctx.queryParam(name);
        if (values == null || values.isEmpty() || values.get(0) == null || values.get(0).isBlank()) {
            throw HttpException.badRequest("Missing query parameter: " + name);
        }
        return values.get(0);
    }

    // Path param parsing (long)
    public static long pathLong(RoutingContext ctx, String name) {
        try {
            return Long.parseLong(ctx.pathParam(name));
        } catch (Exception e) {
            throw HttpException.badRequest("Invalid path parameter '" + name + "': must be a number");
        }
    }

    // ISO-8601 parsers
    public static LocalDateTime parseDateTime(String s, String fieldName) {
        try {
            return LocalDateTime.parse(s);
        } catch (Exception e) {
            throw HttpException.badRequest("Invalid datetime for '" + fieldName + "' (use ISO-8601, e.g. 2024-12-01T10:00:00)");
        }
    }

    public static LocalDate parseDate(String s, String fieldName) {
        try {
            return LocalDate.parse(s);
        } catch (Exception e) {
            throw HttpException.badRequest("Invalid date for '" + fieldName + "' (use ISO-8601, e.g. 1990-01-15)");
        }
    }
}
