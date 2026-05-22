package com.abhinav.airline.booking.model;

import io.vertx.core.json.JsonObject;
import java.time.LocalDate;

public class Passenger {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String passportNumber;
    private LocalDate dateOfBirth;

    public Passenger() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getPassportNumber() { return passportNumber; }
    public void setPassportNumber(String passportNumber) { this.passportNumber = passportNumber; }

    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public JsonObject toJson() {
        return new JsonObject()
                .put("id", id)
                .put("firstName", firstName)
                .put("lastName", lastName)
                .put("email", email)
                .put("phone", phone)
                .put("passportNumber", passportNumber)
                .put("dateOfBirth", dateOfBirth != null ? dateOfBirth.toString() : null);
    }

    public static Passenger fromJson(JsonObject json) {
        Passenger p = new Passenger();
        p.setId(json.getLong("id"));
        p.setFirstName(json.getString("firstName"));
        p.setLastName(json.getString("lastName"));
        p.setEmail(json.getString("email"));
        p.setPhone(json.getString("phone"));
        p.setPassportNumber(json.getString("passportNumber"));
        return p;
    }
}
