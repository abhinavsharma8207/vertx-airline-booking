package com.abhinav.airline.booking.config;

import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;

public class AppConfig {
    public static Future<JsonObject> load(Vertx vertx) {
        // application.json should be on the classpath (src/main/resources/application.json)
        return vertx.fileSystem().readFile("application.json")
                .map(buf -> buf.toJsonObject());
    }
}
