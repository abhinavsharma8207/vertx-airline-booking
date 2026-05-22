package com.abhinav.airline.booking.model;

import io.vertx.core.json.JsonObject;
import java.time.LocalDateTime;

public class Flight {
    private Long id;
    private String flightNumber;
    private Long airlineId;
    private String departureAirport;
    private String arrivalAirport;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private Integer availableSeats;
    private Integer totalSeats;
    private Double price;
    private String status;

    public Flight() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFlightNumber() { return flightNumber; }
    public void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber; }

    public Long getAirlineId() { return airlineId; }
    public void setAirlineId(Long airlineId) { this.airlineId = airlineId; }

    public String getDepartureAirport() { return departureAirport; }
    public void setDepartureAirport(String departureAirport) { this.departureAirport = departureAirport; }

    public String getArrivalAirport() { return arrivalAirport; }
    public void setArrivalAirport(String arrivalAirport) { this.arrivalAirport = arrivalAirport; }

    public LocalDateTime getDepartureTime() { return departureTime; }
    public void setDepartureTime(LocalDateTime departureTime) { this.departureTime = departureTime; }

    public LocalDateTime getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(LocalDateTime arrivalTime) { this.arrivalTime = arrivalTime; }

    public Integer getAvailableSeats() { return availableSeats; }
    public void setAvailableSeats(Integer availableSeats) { this.availableSeats = availableSeats; }

    public Integer getTotalSeats() { return totalSeats; }
    public void setTotalSeats(Integer totalSeats) { this.totalSeats = totalSeats; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public JsonObject toJson() {
        return new JsonObject()
                .put("id", id)
                .put("flightNumber", flightNumber)
                .put("airlineId", airlineId)
                .put("departureAirport", departureAirport)
                .put("arrivalAirport", arrivalAirport)
                .put("departureTime", departureTime != null ? departureTime.toString() : null)
                .put("arrivalTime", arrivalTime != null ? arrivalTime.toString() : null)
                .put("availableSeats", availableSeats)
                .put("totalSeats", totalSeats)
                .put("price", price)
                .put("status", status);
    }

    public static Flight fromJson(JsonObject json) {
        Flight f = new Flight();
        f.setId(json.getLong("id"));
        f.setFlightNumber(json.getString("flightNumber"));
        f.setAirlineId(json.getLong("airlineId"));
        f.setDepartureAirport(json.getString("departureAirport"));
        f.setArrivalAirport(json.getString("arrivalAirport"));
        f.setAvailableSeats(json.getInteger("availableSeats"));
        f.setTotalSeats(json.getInteger("totalSeats"));
        f.setPrice(json.getDouble("price"));
        f.setStatus(json.getString("status"));
        return f;
    }
}
