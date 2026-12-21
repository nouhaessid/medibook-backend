# MediBook — Doctor Appointment Booking API

MediBook is a doctor appointment booking backend built with **Spring Boot**, **Spring Security (JWT)**, **Spring Data JPA**, **PostgreSQL**, and **Flyway**.

Patients search doctors and book free time slots. Doctors manage their availability and their appointments. Admins create doctor accounts and see every appointment.

The backend is a **monolith** exposing a REST API under `/api/v1`, documented with **Swagger UI**. An Angular frontend is planned.

---

## Features

* Register and log in with a JWT.
* Search doctors by specialty, name, and address (public, paginated).
* See a doctor's free slots for a day, and the days that have at least one free slot (public).
* Book, cancel, and view appointments (patient).
* Create and delete 30-minute slots, see them with their appointment, cancel and complete appointments (doctor).
* Create doctor accounts, manage specialties, list all users, and search all appointments (admin).
* No double booking, even when two patients click at the same moment.

---

## Tech Stack

| Area            | Technology                                                  |
| --------------- | ----------------------------------------------------------- |
| Language        | Java 25                                                     |
| Framework       | Spring Boot 4.1.2                                           |
| Security        | Spring Security, custom JWT filter, jjwt, BCrypt            |
| Persistence     | Spring Data JPA (Hibernate), PostgreSQL                     |
| Migrations      | Flyway                                                      |
| Validation      | Jakarta Validation                                          |
| API docs        | springdoc-openapi (Swagger UI)                              |
| Tests           | JUnit 5, Mockito (Testcontainers planned)                   |
| Other           | Lombok, Spring Boot Actuator                                |

---

## Roles

| Role      | What they can do                                                             |
| --------- | ---------------------------------------------------------------------------- |
| `PATIENT` | Book a slot, see and cancel their appointments                               |
| `DOCTOR`  | Manage their slots, see appointments on their slots, cancel and complete them |
| `ADMIN`   | Create doctors, manage specialties, list users, search all appointments       |

Anyone can browse specialties, doctors, and free slots without an account. An account is needed only to book.

---

## Authentication & Authorization

* Authentication uses a custom `OncePerRequestFilter` and a `JwtService` (jjwt). It is **not** an OAuth2 resource server.
* The token contains only the subject (the user's email). On every request, the user is loaded from the database, so the **role is never stored in the token**. A role change in the database applies immediately.
* Endpoints are protected with `@PreAuthorize` on controller methods.
* Passwords are hashed with BCrypt.
* Ownership is checked in the service or the query. A resource that does not exist and a resource that belongs to someone else return the **same 404**, so ids cannot be discovered.
* Public endpoints: `/api/v1/auth/**`, `GET /api/v1/specialties`, and `GET /api/v1/doctors/**` (search, details, free slots). `GET /api/v1/doctors/me` still needs a token. Everything else needs a token.

---

## Class Diagram

A doctor is a `User` with a `DoctorProfile`. The patient of an appointment is a `User`. The doctor of an appointment is reached through its slot.

```mermaid
classDiagram
    class User {
        Integer id
        String firstname
        String lastname
        String email
        String passwordHash
        String phoneNumber
        UserRole role
    }
    class DoctorProfile {
        Integer id
        String biography
        String licenseNumber
        Integer yearsOfExperience
        String clinicAddress
    }
    class Specialty {
        Integer id
        String name
    }
    class Slot {
        Integer id
        LocalDateTime startAt
        LocalDateTime endAt
    }
    class Appointment {
        Integer id
        AppointmentStatus status
        LocalDateTime createdAt
        CancelledBy cancelledBy
        String cancellationReason
    }
    class UserRole {
        <<enumeration>>
        PATIENT
        DOCTOR
        ADMIN
    }
    class AppointmentStatus {
        <<enumeration>>
        BOOKED
        COMPLETED
        CANCELLED
    }
    class CancelledBy {
        <<enumeration>>
        PATIENT
        DOCTOR
    }

    DoctorProfile "0..1" --> "1" User : doctor details
    DoctorProfile "*" --> "1" Specialty : has one specialty
    Slot "*" --> "1" DoctorProfile : defined by
    Appointment "*" --> "1" Slot : booked on
    Appointment "*" --> "1" User : patient
    User ..> UserRole
    Appointment ..> AppointmentStatus
    Appointment ..> CancelledBy
```

* Enums are stored as text in the database.
* A slot has **no "available" field**. It is free when it has no appointment whose status is not `CANCELLED`.
* A slot can have several appointments over time (cancelled ones are kept), but **at most one active one** (`BOOKED` or `COMPLETED`). A partial unique index in PostgreSQL enforces this.

---

## API Overview

Base path: `/api/v1`. The full, interactive documentation is available in Swagger UI (see [Getting Started](#getting-started)).

### Auth

| Method | Path             | Who    | Purpose                    | Success |
| ------ | ---------------- | ------ | -------------------------- | ------- |
| POST   | `/auth/register` | public | Create a patient account   | 202     |
| POST   | `/auth/login`    | public | Log in, returns a JWT      | 200     |

### Users

| Method | Path                | Who                  | Purpose                      | Success |
| ------ | ------------------- | -------------------- | ---------------------------- | ------- |
| GET    | `/users/me`         | any logged-in user   | My account                   | 200     |
| PUT    | `/users/me`         | any logged-in user   | Edit my name and phone       | 204     |
| PUT    | `/users/me/password`| any logged-in user   | Change my password           | 204     |
| GET    | `/users`            | admin                | All users, paginated         | 200     |

### Specialties

| Method | Path                | Who    | Purpose              | Success |
| ------ | ------------------- | ------ | -------------------- | ------- |
| GET    | `/specialties`      | public | List specialties     | 200     |
| POST   | `/specialties`      | admin  | Create a specialty   | 201     |
| PUT    | `/specialties/{id}` | admin  | Rename a specialty   | 204     |
| DELETE | `/specialties/{id}` | admin  | Delete a specialty   | 204     |

### Doctors

| Method | Path            | Who    | Purpose                                                    | Success |
| ------ | --------------- | ------ | ---------------------------------------------------------- | ------- |
| GET    | `/doctors`      | public | Search doctors (`specialtyId`, `name`, `address`, paginated) | 200   |
| GET    | `/doctors/{id}` | public | One doctor's details                                       | 200     |
| GET    | `/doctors/me`   | doctor | My own profile                                             | 200     |
| PUT    | `/doctors/me`   | doctor | Edit my biography, experience, clinic address              | 204     |
| POST   | `/doctors`      | admin  | Create a doctor (user account + profile, one transaction)  | 201     |

### Slots

| Method | Path                                   | Who    | Purpose                                                         | Success |
| ------ | -------------------------------------- | ------ | --------------------------------------------------------------- | ------- |
| GET    | `/doctors/{doctorId}/slots?date`       | public | Free, future slots of one day                                   | 200     |
| GET    | `/doctors/{doctorId}/slots/days?from&to` | public | Days that have at least one free slot (calendar), max 62 days | 200     |
| POST   | `/slots`                               | doctor | Create one 30-minute slot starting at `startAt`                 | 201     |
| GET    | `/slots/me?from&to`                    | doctor | My slots, free and booked, max 62 days. `appointmentId` is `null` when the slot is free | 200 |
| DELETE | `/slots/{id}`                          | doctor | Delete one of my slots                                          | 204     |

### Appointments

| Method | Path                          | Who                                  | Purpose                                              | Success |
| ------ | ----------------------------- | ------------------------------------ | ---------------------------------------------------- | ------- |
| POST   | `/appointments`               | patient                              | Book a slot (`slotId`)                               | 201     |
| GET    | `/appointments/me`            | patient or doctor                    | My appointments (as patient, or on my slots), newest first | 200 |
| GET    | `/appointments/{id}`          | patient or doctor of it, or admin    | Appointment details                                  | 200     |
| PATCH  | `/appointments/{id}/cancel`   | patient or doctor of it              | Cancel with a reason                                 | 204     |
| PATCH  | `/appointments/{id}/complete` | doctor of it                         | Mark as completed (only after it started)            | 204     |
| GET    | `/appointments`               | admin                                | All appointments with optional filters (status, specialty, doctor name, patient name, dates) | 200 |

---

## Business Rules

* **Creating a slot:** it lasts 30 minutes, must start in the future, and cannot overlap another slot of the same doctor. Back-to-back slots are allowed.
* **Booking:** only a free, future slot can be booked.
* **No double booking:** a slot has at most one active appointment (`BOOKED` or `COMPLETED`), enforced by a partial unique index in PostgreSQL.
* **Cancelling:** the appointment is kept with `status = CANCELLED`, the reason, and who cancelled (`PATIENT` or `DOCTOR`). The slot becomes free and can be booked again.
* **Started appointments** cannot be cancelled. Appointments that have **not started** cannot be completed.
* **Admin** can read any appointment but cannot cancel or complete it.
* **Deleting a slot:** refused (409) if it has a `BOOKED` or `COMPLETED` appointment. Its `CANCELLED` appointments are deleted with it.
* **Doctor calendar:** `/slots/me` returns past and future slots, free and booked, so a doctor can look back at his history.
* **Validation:** password 8 to 72 characters, email cannot be edited, phone is optional (8 digits or empty).
* **Dates:** query params use `yyyy-MM-dd`, date-times in bodies use `yyyy-MM-ddTHH:mm:ss`.
* **Pagination:** `page` (from 0) and `size`, with a maximum size per endpoint. Pages are returned as `content` plus a small `page` object (`size`, `number`, `totalElements`, `totalPages`).

---

## Error Codes

| Status | When                                                                                  |
| ------ | ------------------------------------------------------------------------------------- |
| 400    | Validation error, or a business rule on the input (slot in the past, `to` before `from`) |
| 401    | Missing or invalid token, bad credentials                                             |
| 403    | Role not allowed for the endpoint                                                     |
| 404    | Resource not found, or not yours                                                      |
| 409    | Conflict with the current state (already booked, overlap, duplicate email)            |

---

## Project Structure

The code is organized **by feature**, under `com.nouha.medibook`:

```text
auth/          register and login
user/          account and password
specialty/     specialties
doctor/        doctor profiles
slot/          availability slots
appointment/   booking, cancelling, completing, admin search
security/      JWT filter, JWT service, security configuration
exception/     custom exceptions
handler/       global exception handler
```

Each feature follows the same layers: controller, service, repository, entities, request and response records, and a mapper.

---

## Database

PostgreSQL, with the schema and demo data created by a **Flyway** migration (`V1`).

### Demo accounts

The migration creates these accounts for local development. The password of every account is `12345678`.

| Role    | Email              |
| ------- | ------------------ |
| Admin   | `admin@demo.tn`    |
| Doctor  | `ahmed@demo.tn`    |
| Doctor  | `sarra@demo.tn`    |
| Patient | `yasmine@demo.tn`  |
| Patient | `mehdi@demo.tn`    |

The migration also creates 30-minute demo slots (09:00 to 11:30) for the two doctors, for the 14 days after the first run.

> These accounts are for local development only. Remove the demo data before any real deployment.

---

## Getting Started

### Requirements

* Java 25
* PostgreSQL

### 1. Clone the repository

```bash
git clone https://github.com/nouhaessid/medibook-backend.git
cd medibook-backend
```

### 2. Create the database and configure the application

Create an empty PostgreSQL database, then set the datasource and the JWT settings in `application.properties` (or as environment variables):

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/<your_database>
spring.datasource.username=<your_username>
spring.datasource.password=<your_password>
```

Also set the JWT secret and the token expiration.

### 3. Run the application

```bash
./mvnw spring-boot:run
```

Flyway creates the tables and the demo data on the first start.

### 4. Open Swagger UI

```text
http://localhost:8080/swagger-ui.html
```

1. Call `POST /api/v1/auth/login` with a demo account.
2. Copy the token and click **Authorize**. Paste the token only, without the word `Bearer`.
3. Try the endpoints.

---

## Testing

* **Unit tests** (JUnit 5 and Mockito) for the business rules in the services.
* **Planned:** controller security tests (401, 403, 201) and Testcontainers integration tests (double booking, partial unique index).

Run the tests:

```bash
./mvnw test
```

---

## Known Limitations

* Registering with an existing email returns 409, which reveals that the email has an account.
* Doctors are created by an admin, who sets the first password. The first admin comes from the Flyway migration.
* There is no `DELETE /doctors`: a doctor always has slots, and deactivating accounts would need an `enabled` field.
* Two simultaneous slot creations by the same doctor could both pass the overlap check.
* Deleting a slot also deletes its cancelled appointments, so they disappear from the patient's history.
* No email verification.

---

## Future Improvements

* Angular frontend
* Doctor application flow (apply, then admin approves)
* Create several slots at once (for example, a whole morning)
* Controller security tests and Testcontainers integration tests
* CI/CD pipeline and free-tier deployment
* Email notifications and email verification
* Rate limiting on public endpoints
