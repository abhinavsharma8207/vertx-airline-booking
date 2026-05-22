package com.abhinav.airline.booking;

import io.vertx.core.Vertx;

public class Launcher {
    public static void main(String[] args) {
        Vertx vertx = Vertx.vertx();
        vertx.deployVerticle(new MainVerticle())
                .onSuccess(id -> System.out.println("MainVerticle deployed with ID: " + id))
                .onFailure(err -> {
                    err.printStackTrace();
                    vertx.close();
                });
    }
}
