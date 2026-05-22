package com.abhinav.airline.booking;

import com.abhinav.airline.booking.handler.AirlineHandler;
import com.abhinav.airline.booking.handler.BookingHandler;
import com.abhinav.airline.booking.handler.FlightHandler;
import com.abhinav.airline.booking.handler.PassengerHandler;
import com.abhinav.airline.booking.service.DatabaseService;
import com.abhinav.airline.booking.service.impl.AirlineServiceImpl;
import com.abhinav.airline.booking.service.impl.BookingServiceImpl;
import com.abhinav.airline.booking.service.impl.FlightServiceImpl;
import com.abhinav.airline.booking.service.impl.PassengerServiceImpl;
import com.abhinav.airline.booking.web.GlobalErrorHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.core.json.jackson.DatabindCodec;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.handler.BodyHandler;
import io.vertx.ext.web.handler.LoggerHandler;
import io.vertx.sqlclient.Row;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class MainVerticle extends AbstractVerticle {

    private DatabaseService db;

    @Override
    public void start(Promise<Void> startPromise) {
        // Load config
        JsonObject cfg = readJsonResource("application.json");
        if (cfg == null) {
            startPromise.fail("Unable to load application.json from classpath");
            return;
        }

        // Configure Jackson for java.time
        ObjectMapper mapper = DatabindCodec.mapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // Init DB (pool + schema + seed) then start HTTP
        this.db = new DatabaseService(vertx, cfg);
        db.initDatabase()
                .compose(v -> startHttpServer(cfg))
                .onSuccess(v -> startPromise.complete())
                .onFailure(startPromise::fail);
    }

    private Future<Void> startHttpServer(JsonObject cfg) {
        JsonObject server = cfg.getJsonObject("server", new JsonObject());
        final int port = server.getInteger("port", 8080);
        final String host = server.getString("host", "0.0.0.0");

        Router router = Router.router(vertx);
        router.route().handler(BodyHandler.create());
        router.route().handler(LoggerHandler.create());
        router.route().failureHandler(new GlobalErrorHandler());

        // Services (pass DatabaseService so impls can use both pool + jdbcPool)
        var airlineSvc   = new AirlineServiceImpl(db);
        var flightSvc    = new FlightServiceImpl(db);
        var passengerSvc = new PassengerServiceImpl(db);
        var bookingSvc   = new BookingServiceImpl(db);

        // Handlers
        var airlineH   = new AirlineHandler(airlineSvc);
        var flightH    = new FlightHandler(flightSvc);
        var passengerH = new PassengerHandler(passengerSvc);
        var bookingH   = new BookingHandler(bookingSvc);

        // Health
        router.get("/health").handler(ctx -> ctx.response().end("OK"));

        // Airlines
        router.get ("/airlines").handler(airlineH::listAll);
        router.post("/airlines").handler(airlineH::create);

        // Flights
        router.get ("/flights/search").handler(flightH::searchByRoute);
        router.get ("/flights/:id").handler(flightH::getOne);
        router.post("/flights").handler(flightH::create);

        // Passengers
        router.post("/passengers").handler(passengerH::create);

        // Bookings
        router.post  ("/bookings").handler(bookingH::create);
        router.get   ("/bookings/:id").handler(bookingH::getOne);
        router.delete("/bookings/:id").handler(bookingH::cancel);
        router.get   ("/passengers/:passengerId/bookings").handler(bookingH::listByPassenger);

        return vertx.createHttpServer()
                .requestHandler(router)
                .listen(port, host)
                .mapEmpty();
    }

    /** Utility: read a JSON file from classpath into a JsonObject. */
    private static JsonObject readJsonResource(String name) {
        ClassLoader cl = MainVerticle.class.getClassLoader();
        try (InputStream is = cl.getResourceAsStream(name)) {
            if (is == null) return null;
            try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line).append('\n');
                return new JsonObject(sb.toString());
            }
        } catch (Exception e) {
            return null;
        }
    }
}
