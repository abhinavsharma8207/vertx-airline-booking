package com.abhinav.airline.booking;

import io.vertx.core.DeploymentOptions;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonArray;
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
public class FlightHandlerTest {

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

    private WebClient client(Vertx vertx) {
        return WebClient.create(vertx,
                new WebClientOptions().setDefaultHost(HOST).setDefaultPort(PORT));
    }

    private Long fetchAnyAirlineId(WebClient client) {
        // Blocking helper for simplicity in test flow (kept short)
        var res = client.get("/airlines").send().toCompletionStage().toCompletableFuture().join();
        JsonArray rows = res.bodyAsJsonArray();
        assertThat(rows).isNotNull().isNotEmpty();
        return rows.getJsonObject(0).getLong("id");
    }

    @Test
    void testCreateAndGetFlight(Vertx vertx, VertxTestContext ctx) {
        WebClient client = client(vertx);
        Long airlineId = fetchAnyAirlineId(client);

        JsonObject body = new JsonObject()
                .put("flightNumber", "UT1001")
                .put("airlineId", airlineId)
                .put("departureAirport", "LHR")
                .put("arrivalAirport", "JFK")
                .put("departureTime", "2030-01-01T10:00:00")
                .put("arrivalTime", "2030-01-01T18:00:00")
                .put("totalSeats", 300)
                .put("availableSeats", 300)
                .put("price", 599.99);

        client.post("/flights").sendJsonObject(body)
                .compose(postRes -> {
                    ctx.verify(() -> {
                        assertThat(postRes.statusCode()).isEqualTo(201);
                        assertThat(postRes.getHeader("content-type")).containsIgnoringCase("application/json");
                    });
                    Long id = postRes.bodyAsJsonObject().getLong("id");
                    assertThat(id).isNotNull().isPositive();
                    return client.get("/flights/" + id).send();
                })
                .onComplete(ar -> {
                    if (ar.failed()) { ctx.failNow(ar.cause()); return; }

                    ctx.verify(() -> {
                        var res = ar.result();
                        assertThat(res.statusCode()).isEqualTo(200);
                        JsonObject f = res.bodyAsJsonObject();
                        assertThat(f.getString("flightNumber")).isEqualTo("UT1001");
                        assertThat(f.getString("departureAirport")).isEqualTo("LHR");
                        assertThat(f.getString("arrivalAirport")).isEqualTo("JFK");
                    });

                    ctx.completeNow();
                });
    }

    @Test
    void testSearchByRoute(Vertx vertx, VertxTestContext ctx) {
        WebClient client = client(vertx);

        // 1) Ensure there is at least one airline
        Long airlineId = anyAirlineId(client);

        // 2) Create a known flight LHR -> JFK that we can search for
        JsonObject flight = new JsonObject()
                .put("flightNumber", "SRCH1001")
                .put("airlineId", airlineId)
                .put("departureAirport", "LHR")
                .put("arrivalAirport", "JFK")
                .put("departureTime", "2035-03-01T10:00:00")
                .put("arrivalTime",   "2035-03-01T18:00:00")
                .put("totalSeats", 200)
                .put("availableSeats", 200)
                .put("price", 450.00);

        client.post("/flights").sendJsonObject(flight)
                .compose(postRes -> {
                    ctx.verify(() -> {
                        assertThat(postRes.statusCode()).isEqualTo(201);
                    });
                    // 3) Now search by route
                    return client.get("/flights/search?from=LHR&to=JFK").send();
                })
                .onComplete(ar -> {
                    if (ar.failed()) { ctx.failNow(ar.cause()); return; }

                    ctx.verify(() -> {
                        var res = ar.result();
                        assertThat(res.statusCode()).isEqualTo(200);
                        JsonObject payload = res.bodyAsJsonObject();
                        assertThat(payload.containsKey("items")).isTrue();
                        var items = payload.getJsonArray("items");
                        assertThat(items).isNotNull().isNotEmpty();

                        // Optionally assert the flight we just created is in there
                        boolean found = items.stream()
                                .map(o -> (JsonObject) o)
                                .anyMatch(f -> "SRCH1001".equals(f.getString("flightNumber")));
                        assertThat(found).isTrue();
                    });

                    ctx.completeNow();
                });
    }
    private Long anyAirlineId(WebClient client) {
        // Try to fetch existing airlines first
        var res = client.get("/airlines").send().toCompletionStage().toCompletableFuture().join();
        if (res.statusCode() == 200) {
            var arr = res.bodyAsJsonArray();
            if (arr != null && !arr.isEmpty()) {
                return arr.getJsonObject(0).getLong("id");
            }
        }

        // Otherwise create one
        JsonObject airline = new JsonObject()
                .put("code", "UT")
                .put("name", "UnitTestAir")
                .put("country", "Testland");

        var created = client.post("/airlines")
                .sendJsonObject(airline)
                .toCompletionStage()
                .toCompletableFuture()
                .join();

        if (created.statusCode() == 201) {
            return created.bodyAsJsonObject().getLong("id");
        }
        throw new IllegalStateException("Could not create airline for test");
    }

}
