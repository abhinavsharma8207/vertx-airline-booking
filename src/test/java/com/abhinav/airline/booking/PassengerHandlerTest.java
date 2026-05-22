package com.abhinav.airline.booking;

import io.vertx.core.DeploymentOptions;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.client.WebClient;
import io.vertx.ext.web.client.WebClientOptions;
import io.vertx.junit5.VertxExtension;
import io.vertx.junit5.VertxTestContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(VertxExtension.class)
public class PassengerHandlerTest {

    private static final String HOST = "localhost";
    private static final int PORT = 8080;

    @BeforeEach
    void setup(Vertx vertx, VertxTestContext ctx) {
        vertx.deployVerticle(new MainVerticle(), new DeploymentOptions())
                .onComplete(ar -> {
                    if (ar.failed()) ctx.failNow(ar.cause());
                    else ctx.completeNow();
                });
    }

    @Test
    void testCreatePassenger(Vertx vertx, VertxTestContext ctx) {
        WebClient client = WebClient.create(vertx,
                new WebClientOptions().setDefaultHost(HOST).setDefaultPort(PORT));

        JsonObject body = new JsonObject()
                .put("firstName", "John")
                .put("lastName", "Smith")
                .put("email", "john.smith@test.example")
                .put("phone", "+1-555-0000")
                .put("passportNumber", "P1234567")
                .put("dateOfBirth", "1990-01-15");

        client.post("/passengers").sendJsonObject(body)
                .onComplete(ar -> {
                    if (ar.failed()) { ctx.failNow(ar.cause()); return; }

                    ctx.verify(() -> {
                        var res = ar.result();
                        assertThat(res.statusCode()).isEqualTo(201);
                        assertThat(res.getHeader("content-type")).containsIgnoringCase("application/json");
                        Long id = res.bodyAsJsonObject().getLong("id");
                        assertThat(id).isNotNull().isPositive();
                    });

                    ctx.completeNow();
                });
    }
}
