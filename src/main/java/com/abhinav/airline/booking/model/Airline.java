package com.abhinav.airline.booking.model;

import io.vertx.core.json.JsonObject;
import java.time.LocalDateTime;

public class Airline {
    private Long id;
    private String code;
    private String name;
    private String country;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Airline() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public JsonObject toJson() {
        return new JsonObject()
                .put("id", id)
                .put("code", code)
                .put("name", name)
                .put("country", country)
                .put("createdAt", createdAt != null ? createdAt.toString() : null)
                .put("updatedAt", updatedAt != null ? updatedAt.toString() : null);
    }

    public static Airline fromJson(JsonObject json) {
        Airline a = new Airline();
        a.setId(json.getLong("id"));
        a.setCode(json.getString("code"));
        a.setName(json.getString("name"));
        a.setCountry(json.getString("country"));
        return a;
    }
}
