# Airline Booking System — Reactive REST API

A high-performance, fully reactive RESTful API for an international airline booking platform, built with **Eclipse Vert.x 5** and **Java 21**. Designed to handle high-throughput, low-latency booking operations across global airline networks.

## Overview

This project demonstrates mastery of reactive programming principles using the Vert.x toolkit — non-blocking I/O, event-driven architecture, async database operations, and production-ready containerisation.

The system manages the full lifecycle of airline reservations: flight search, passenger management, booking creation, and cancellation — modelled after real-world reservation platforms.

## Technology Stack

| Component | Technology | Version |
|---|---|---|
| Language | Java (OpenJDK) | 21 LTS |
| Framework | Eclipse Vert.x | 5.0.4+ |
| Database | H2 (embedded) | Latest |
| DB Client | Vert.x Reactive SQL Client | 5.0.4+ |
| Testing | JUnit 5 + Vert.x Test | Latest |
| Coverage | JaCoCo | 0.8.12+ |
| Build | Apache Maven | 3.8+ |

## Architecture

Clean layered architecture with strict separation of concerns:

```
src/
├── main/java/com/airline/booking/
│   ├── MainVerticle.java        # HTTP server + router initialisation
│   ├── model/                   # Domain entities
│   ├── dto/                     # Data Transfer Objects
│   ├── service/                 # Business logic + DB operations
│   └── handler/                 # HTTP request handlers
└── test/java/com/airline/booking/
    └── AirlineHandlerTest.java
```

**Key design decisions:**
- All database operations use Vert.x reactive SQL client — zero blocking JDBC
- Future composition for clean async chaining across handler → service → DB layers
- Event loop safe throughout — no Thread.sleep(), no blocking calls
- Proper backpressure handling for high-concurrency scenarios

## API Endpoints

### Airlines
```
POST   /airlines                          # Add a new airline
GET    /airlines                          # List all airlines
```

### Flights
```
POST   /flights                           # Add a new flight
GET    /flights/{id}                      # Get flight details
GET    /flights/search?from=X&to=Y        # Search flights by route
```

### Passengers
```
POST   /passengers                        # Register a passenger
```

### Bookings
```
POST   /bookings                          # Create a booking
GET    /bookings/{id}                     # Get booking details
DELETE /bookings/{id}                     # Cancel a booking
GET    /passengers/{id}/bookings          # List passenger bookings
```

## Getting Started

### Prerequisites
- Java 21
- Maven 3.8+
- Docker (optional)

### Run Locally

```bash
# Install dependencies
mvn clean install

# Run the application
mvn exec:java

# Run tests
mvn test

# Run with coverage report
mvn clean verify

# View coverage report
open target/site/jacoco/index.html
```

### Docker

```bash
# Build image
docker build -t airline-booking .

# Run container
docker run -p 8080:8080 airline-booking
```

## Sample Usage

```bash
# List all airlines
curl http://localhost:8080/airlines

# Add an airline
curl -X POST http://localhost:8080/airlines \
  -H "Content-Type: application/json" \
  -d '{"code":"EK","name":"Emirates","country":"United Arab Emirates"}'

# Search flights
curl "http://localhost:8080/flights/search?from=DXB&to=LHR"

# Create a booking
curl -X POST http://localhost:8080/bookings \
  -H "Content-Type: application/json" \
  -d '{"passengerId":1,"flightId":1,"seatNumber":"12A"}'
```

## Test Coverage

Enforced via JaCoCo Maven plugin:

- Line coverage: 85% minimum
- Instruction coverage: 85% minimum
- Branch coverage: 80% minimum

Build fails automatically if thresholds are not met.

## What This Demonstrates

- **Reactive programming** — Vert.x Futures, Promise chaining, non-blocking async flows
- **Event-driven architecture** — Event loop affinity, zero blocking operations
- **Production-ready engineering** — SLO-aware design, error propagation, graceful failure handling
- **Clean architecture** — Handler → Service → DB separation, DTOs, domain modelling
- **DevOps readiness** — Dockerised, Maven lifecycle, coverage enforcement
