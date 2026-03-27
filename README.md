# Ticketing API

REST API untuk sistem ticketing event menggunakan Java Spring Boot.

## Fitur Utama

-   Authentication dengan JWT
-   Role-based access control: ADMIN dan USER
-   CRUD event
-   Booking ticket
-   Cancel ticket
-   Report summary
-   Report per event
-   Swagger documentation
-   Flyway database migration
-   Docker support

## Tech Stack

-   Java 17
-   Spring Boot 3.3.5
-   Spring Security
-   Spring Data JPA
-   Hibernate
-   MySQL 8
-   Flyway
-   JWT
-   Maven
-   Docker
-   GitHub Actions

## Cara Menjalankan Secara Lokal

### 1. Clone repository

    git clone <repository-url>
    cd ticketing-api

### 2. Buat database

    CREATE DATABASE ticketing_db;

### 3. Set environment variable (PowerShell)

    $env:DB_URL="jdbc:mysql://localhost:3306/ticketing_db"
    $env:DB_USERNAME="root"
    $env:DB_PASSWORD="root"
    $env:JWT_SECRET="your-secret-key"

### 4. Run aplikasi

    .\mvnw.cmd spring-boot:run -DskipTests

## Swagger

-   http://localhost:8080/swagger-ui.html

## Akun Default

-   email: admin@ticketing.local
-   password: Admin123!

## Endpoint Utama

### Auth

-   POST /api/auth/register
-   POST /api/auth/login

### Events

-   GET /api/events
-   POST /api/events
-   PUT /api/events/{id}
-   DELETE /api/events/{id}

### Tickets

-   GET /api/tickets
-   GET /api/tickets/{id}
-   POST /api/tickets
-   PATCH /api/tickets/{id}/cancel

### Reports

-   GET /api/reports/summary
-   GET /api/reports/events/{eventId}

## Docker

    docker compose up --build

## Author

elBezali
