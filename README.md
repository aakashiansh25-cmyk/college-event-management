# CampusEvents — College Event Management System

A simple Spring Boot web app built from the PRD: admins create and manage events, students browse, register, and track the events they're attending.

**Stack:** Java 17 · Spring Boot 3 · Spring MVC + Thymeleaf · Spring Security · Spring Data JPA · H2 (default) or MySQL · Bootstrap 5

## Run it

You need **Java 17 or newer** and **Maven**.

```bash
# macOS (Homebrew) — installs Maven and a JDK
brew install maven

# from this folder
mvn spring-boot:run
```

Open http://localhost:8080 and log in:

| Role    | Email               | Password     |
|---------|---------------------|--------------|
| Admin   | admin@college.edu   | admin123     |
| Student | student@college.edu | student123   |

Sample events are created on first startup. Data is stored in `./data/` (H2 file database), and uploaded posters go to `./uploads/posters/`. Delete the `data` folder to start fresh.

**IntelliJ / Eclipse:** open the folder as a Maven project and run `CollegeEventsApplication`.

### Using MySQL instead of H2

1. Put your MySQL username/password in `src/main/resources/application-mysql.properties`.
2. Run with the `mysql` profile:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

The `college_events` database and tables are created automatically.

### Tests

```bash
mvn test
```

Service tests cover the registration rules: capacity, deadline, duplicates, cancelled events, and cancel → re-register.

## What's included

| Area | Features |
|---|---|
| Auth | Student sign-up (unique email + roll no.), login/logout, BCrypt, role-based access |
| Students | Event grid with search, category chips, Upcoming/Completed filter · event detail with Register/Cancel · My Events (upcoming/past + attendance) · profile & password |
| Admins | Dashboard (stats + next 5 events with fill rate) · create/edit/cancel/delete events with poster upload · registration list, attendance checkboxes, CSV export · user list with promote-to-admin |
| Rules | Capacity and deadline enforced; registration runs in a transaction with the event row locked so the last seat can't be double-booked; can't delete events with registrations; can't lower capacity below current registrations |

## Project layout

```
src/main/java/com/college/events/
├── config/       SecurityConfig, WebConfig, DataSeeder
├── controller/   Auth, Event, Student, Admin, AdminEvent controllers
├── service/      UserService, EventService, RegistrationService, FileStorageService
├── repository/   Spring Data JPA repositories
├── entity/       User, Event, Registration + enums
├── dto/          Form objects
└── exception/    BusinessException, NotFoundException, GlobalExceptionHandler
src/main/resources/
├── templates/    layout/, auth/, events/, admin/, error/
├── static/css/   app.css
└── application.properties
```

Default credentials and the demo data switch live in `application.properties` (`app.admin.*`, `app.seed-demo-data`).
