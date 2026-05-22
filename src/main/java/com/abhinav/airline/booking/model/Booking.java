package com.abhinav.airline.booking.model;

import io.vertx.core.json.JsonObject;
import java.time.LocalDateTime;

public class Booking {
    private Long id;
    private String bookingReference;
    private Long passengerId;
    private Long flightId;
    private String seatNumber;
    private String status;
    private Double totalAmount;
    private LocalDateTime bookingDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Booking() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getBookingReference() { return bookingReference; }
    public void setBookingReference(String bookingReference) { this.bookingReference = bookingReference; }

    public Long getPassengerId() { return passengerId; }
    public void setPassengerId(Long passengerId) { this.passengerId = passengerId; }

    public Long getFlightId() { return flightId; }
    public void setFlightId(Long flightId) { this.flightId = flightId; }

    public String getSeatNumber() { return seatNumber; }
    public void setSeatNumber(String seatNumber) { this.seatNumber = seatNumber; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(Double totalAmount) { this.totalAmount = totalAmount; }

    public LocalDateTime getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDateTime bookingDate) { this.bookingDate = bookingDate; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public JsonObject toJson() {
        return new JsonObject()
                .put("id", id)
                .put("bookingReference", bookingReference)
                .put("passengerId", passengerId)
                .put("flightId", flightId)
                .put("seatNumber", seatNumber)
                .put("status", status)
                .put("totalAmount", totalAmount)
                .put("bookingDate", bookingDate != null ? bookingDate.toString() : null)
                .put("createdAt", createdAt != null ? createdAt.toString() : null)
                .put("updatedAt", updatedAt != null ? updatedAt.toString() : null);
    }

    public static Booking fromJson(JsonObject json) {
        Booking b = new Booking();
        b.setId(json.getLong("id"));
        b.setBookingReference(json.getString("bookingReference"));
        b.setPassengerId(json.getLong("passengerId"));
        b.setFlightId(json.getLong("flightId"));
        b.setSeatNumber(json.getString("seatNumber"));
        b.setStatus(json.getString("status"));
        b.setTotalAmount(json.getDouble("totalAmount"));
        return b;
    }
}
