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
public class BookingHandlerTest {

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

    private Long anyAirlineId(WebClient client) {
        var res = client.get("/airlines").send().toCompletionStage().toCompletableFuture().join();
        JsonArray rows = res.bodyAsJsonArray();
        assertThat(rows).isNotNull().isNotEmpty();
        return rows.getJsonObject(0).getLong("id");
    }

    private Long createPassenger(WebClient client) {
        JsonObject p = new JsonObject()
                .put("firstName", "Alice")
                .put("lastName", "Doe")
                .put("email", "alice.doe+" + System.nanoTime() + "@test.example")
                .put("phone", "+1-555-1111")
                .put("passportNumber", "X909090")
                .put("dateOfBirth", "1988-06-10");
        var res = client.post("/passengers").sendJsonObject(p)
                .toCompletionStage().toCompletableFuture().join();
        assertThat(res.statusCode()).isEqualTo(201);
        return res.bodyAsJsonObject().getLong("id");
    }

    private Long createFlight(WebClient client, Long airlineId) {
        JsonObject f = new JsonObject()
                .put("flightNumber", "BK2002")
                .put("airlineId", airlineId)
                .put("departureAirport", "DXB")
                .put("arrivalAirport", "LHR")
                .put("departureTime", "2031-02-02T09:00:00")
                .put("arrivalTime", "2031-02-02T13:30:00")
                .put("totalSeats", 250)
                .put("availableSeats", 250)
                .put("price", 499.50);
        var res = client.post("/flights").sendJsonObject(f)
                .toCompletionStage().toCompletableFuture().join();
        assertThat(res.statusCode()).isEqualTo(201);
        return res.bodyAsJsonObject().getLong("id");
    }

    @Test
    void testFullBookingFlow(Vertx vertx, VertxTestContext ctx) {
        WebClient client = client(vertx);

        Long airlineId   = anyAirlineId(client);
        Long passengerId = createPassenger(client);
        Long flightId    = createFlight(client, airlineId);

        // Create Booking
        JsonObject b = new JsonObject()
                .put("passengerId", passengerId)
                .put("flightId", flightId)
                .put("seatNumber", "12A");

        client.post("/bookings").sendJsonObject(b)
                .compose(createRes -> {
                    ctx.verify(() -> {
                        assertThat(createRes.statusCode()).isEqualTo(201);
                    });
                    Long bookingId = createRes.bodyAsJsonObject().getLong("id");
                    assertThat(bookingId).isNotNull().isPositive();

                    // Get booking by id
                    return client.get("/bookings/" + bookingId).send()
                            .compose(getRes -> {
                                ctx.verify(() -> {
                                    assertThat(getRes.statusCode()).isEqualTo(200);
                                    JsonObject booking = getRes.bodyAsJsonObject();
                                    assertThat(booking.getLong("passengerId")).isEqualTo(passengerId);
                                    assertThat(booking.getLong("flightId")).isEqualTo(flightId);
                                    assertThat(booking.getString("seatNumber")).isEqualTo("12A");
                                    assertThat(booking.getString("status")).isEqualTo("CONFIRMED");
                                });

                                // List bookings for passenger
                                return client.get("/passengers/" + passengerId + "/bookings").send()
                                        .compose(listRes -> {
                                            ctx.verify(() -> {
                                                assertThat(listRes.statusCode()).isEqualTo(200);
                                                var arr = listRes.bodyAsJsonArray();
                                                assertThat(arr).isNotNull().isNotEmpty();
                                            });

                                            // Cancel (DELETE) booking
                                            return client.delete("/bookings/" + bookingId).send();
                                        });
                            });
                })
                .onComplete(ar -> {
                    if (ar.failed()) { ctx.failNow(ar.cause()); return; }

                    ctx.verify(() -> {
                        var delRes = ar.result();
                        assertThat(delRes.statusCode()).isIn(204, 200); // your handler returns 204
                    });

                    ctx.completeNow();
                });
    }
}
