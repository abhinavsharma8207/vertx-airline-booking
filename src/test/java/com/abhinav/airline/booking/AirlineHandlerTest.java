package com.abhinav.airline.booking;

import io.vertx.core.DeploymentOptions;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonArray;
import io.vertx.ext.web.client.WebClient;
import io.vertx.ext.web.client.WebClientOptions;
import io.vertx.junit5.VertxExtension;
import io.vertx.junit5.VertxTestContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(VertxExtension.class)
public class AirlineHandlerTest {

    private static final int PORT = 8080;
    private static final String HOST = "localhost";

    @BeforeEach
    void setUp(Vertx vertx, VertxTestContext ctx) {
        // Deploy the app before each test so DB is (re)seeded by DatabaseService.initDatabase()
        vertx.deployVerticle(new MainVerticle(), new DeploymentOptions())
                .onComplete(ar -> {
                    if (ar.failed()) {
                        ctx.failNow(ar.cause());
                    } else {
                        ctx.completeNow();
                    }
                });
    }

    @Test
    void testGetAllAirlines(Vertx vertx, VertxTestContext ctx) {
        WebClient client = WebClient.create(vertx,
                new WebClientOptions().setDefaultHost(HOST).setDefaultPort(PORT));

        client.get("/airlines")
                .send()
                .onComplete(ar -> {
                    if (ar.failed()) {
                        ctx.failNow(ar.cause());
                        return;
                    }

                    ctx.verify(() -> {
                        var res = ar.result();
                        assertThat(res.statusCode()).isEqualTo(200);
                        assertThat(res.getHeader("content-type")).containsIgnoringCase("application/json");

                        JsonArray body = res.bodyAsJsonArray();
                        assertThat(body).isNotNull();
                        // Because your seed data inserts multiple airlines
                        assertThat(body.size()).isGreaterThan(0);

                        // Spot-check the first element has expected fields
                        var first = body.getJsonObject(0);
                        assertThat(first).isNotNull();
                        assertThat(first.getMap())
                                .containsKeys("id", "code", "name", "country");
                    });

                    ctx.completeNow();
                });
    }

    @Test
    void testCreateAirlineAndList(Vertx vertx, VertxTestContext ctx) {
        WebClient client = WebClient.create(vertx,
                new WebClientOptions().setDefaultHost(HOST).setDefaultPort(PORT));

        // Make a unique code to avoid UNIQUE(code) collisions across runs
        String code = "T" + (System.currentTimeMillis() % 100000);

        var body = new io.vertx.core.json.JsonObject()
                .put("code", code)
                .put("name", "Test Airline")
                .put("country", "Testland");

        client.post("/airlines")
                .sendJsonObject(body)
                .compose(res -> {
                    if (res.statusCode() != 201) {
                        return io.vertx.core.Future.failedFuture("Expected 201 but was " + res.statusCode() + " -> " + res.bodyAsString());
                    }
                    var json = res.bodyAsJsonObject();
                    // returned: {"id": <number>}
                    if (json == null || !json.containsKey("id")) {
                        return io.vertx.core.Future.failedFuture("POST /airlines did not return an id: " + res.bodyAsString());
                    }
                    // now GET /airlines and verify
                    return client.get("/airlines").send();
                })
                .onComplete(ar -> {
                    if (ar.failed()) { ctx.failNow(ar.cause()); return; }

                    ctx.verify(() -> {
                        var res2 = ar.result();
                        assertThat(res2.statusCode()).isEqualTo(200);
                        var arr = res2.bodyAsJsonArray();
                        assertThat(arr).isNotNull();

                        boolean found = arr.stream()
                                .filter(o -> o instanceof io.vertx.core.json.JsonObject)
                                .map(o -> (io.vertx.core.json.JsonObject) o)
                                .anyMatch(j -> code.equals(j.getString("code")));

                        assertThat(found)
                                .as("Newly created airline with code %s should be present in GET /airlines", code)
                                .isTrue();
                    });

                    ctx.completeNow();
                });
    }

}
