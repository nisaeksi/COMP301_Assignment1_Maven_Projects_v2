# Vehicle Service Management

## COMP 301 – Assignment 1
Synchronous Communication Between Microservices

### Project Description

A vehicle service management application that manages
customers, vehicles, service appointments and appointment
items.

The application communicates synchronously with the
Parts Inventory Service using Spring RestClient to
retrieve part prices and check stock availability.

## Technologies

- Java 21
- Spring Boot 4.2.0
- Maven
- Spring Web
- Spring Data JPA
- H2 Database
- Lombok
- Spring RestClient

## Architecture

- Controller Layer
- Service Layer
- Repository Layer
- Entity Layer
- DTO Layer
- Remote Client Layer
- Global Exception Handling

## Run Locally (No Docker)

1. Start the instructor parts-inventory-service:

   mvn spring-boot:run

   Port: 8081

2. Start the vehicle-service-management application:

   mvn spring-boot:run

   Port: 8080

3. Health check:

   http://localhost:8080/api/health

4. H2 Console:

   http://localhost:8080/h2-console

   JDBC URL: jdbc:h2:mem:vehiclesdb
   Username: sa
   Password: blank

## REST API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/customers | Register customer |
| POST | /api/customers/{id}/vehicles | Register vehicle |
| GET | /api/customers/{id}/vehicles | List customer vehicles |
| POST | /api/appointments | Create appointment |
| GET | /api/appointments/{id} | Get appointment details |
| GET | /api/customers/{id}/appointments | List customer appointments |
| GET | /api/vehicles/{id}/appointments | List vehicle appointments |
| GET | /api/customers/{id}/appointments/total | Get total appointment value |

## Business Rules

- A vehicle must belong to an existing customer.
- An appointment must reference an existing customer and vehicle.
- The selected vehicle must belong to the specified customer.
- Part IDs and quantities must be valid.
- Prices are retrieved from the Parts Inventory Service.
- Appointment totals are calculated on the server.
- Appointments are saved only if all requested parts are available.

## Repository Queries

- JPQL: Retrieve appointments by customer ID.
- Named Query: Retrieve appointments by vehicle ID,
  ordered by appointment date.
- Named Query: Calculate the total estimated appointment
  value of a customer.
- JPQL: Retrieve appointments by status and date.

## Error Handling

Centralized exception handling is implemented using
@RestControllerAdvice.

| HTTP Status | Description |
|-------------|-------------|
| 400 | Invalid request data |
| 404 | Resource or part not found |
| 409 | Insufficient stock |
| 503 | Parts Inventory Service unavailable |

## Testing

Tests can be executed using IntelliJ HTTP Client.

Open the requests.http file and execute each request
individually.

Both applications must be running before testing.

| Test | Expected Result |
|------|-----------------|
| Register customer | 200 or 201 |
| Register vehicle | 200 or 201 |
| List customer vehicles | 200 |
| Create appointment | 201 |
| Retrieve appointment details | 200 |
| Insufficient stock | 409 |
| Unknown part ID | 404 |
| Inventory service unavailable | 503 |
| Invalid request data | 400 |
| Appointments by customer | 200 |
| Appointments by vehicle | 200 |
| Total appointment value | 200 |

For the unavailable service test, stop the Parts Inventory
Service while keeping Vehicle Service Management running.

Restart the Parts Inventory Service after the test.

## Database

The application uses an H2 in-memory database.
Data may be lost when the application is restarted.