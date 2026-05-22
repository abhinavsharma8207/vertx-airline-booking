package com.abhinav.airline.booking.web;

import io.vertx.core.Handler;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;

public class GlobalErrorHandler implements Handler<RoutingContext> {

    @Override
    public void handle(RoutingContext ctx) {
        Throwable t = ctx.failure();
        int status = ctx.statusCode() > 0 ? ctx.statusCode() : 500;

        if (t instanceof HttpException he) {
            ResponseUtil.error(ctx, he.getStatus(), he.getMessage());
            return;
        }

        // Common JSON/body mistakes
        if (t instanceof io.vertx.core.json.DecodeException) {
            ResponseUtil.error(ctx, 400, "Invalid JSON payload");
            return;
        }

        // Fallback 500 with a safe message
        String msg = (t != null && t.getMessage() != null) ? t.getMessage() : "Internal Server Error";
        ResponseUtil.error(ctx, status >= 400 ? status : 500, msg);
    }
}
