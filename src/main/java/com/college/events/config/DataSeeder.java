package com.college.events.config;

import com.college.events.entity.Category;
import com.college.events.entity.Event;
import com.college.events.entity.User;
import com.college.events.repository.EventRepository;
import com.college.events.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * On first startup: creates the default admin, and (if app.seed-demo-data=true)
 * a demo student plus a few sample events so the app isn't empty.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserService userService;
    private final EventRepository eventRepository;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Value("${app.seed-demo-data:true}")
    private boolean seedDemoData;

    public DataSeeder(UserService userService, EventRepository eventRepository) {
        this.userService = userService;
        this.eventRepository = eventRepository;
    }

    @Override
    public void run(String... args) {
        if (!userService.adminExists()) {
            User admin = userService.createAdmin("Event Cell Admin", adminEmail, adminPassword);
            log.info("Created default admin: {} / {}", adminEmail, adminPassword);

            if (seedDemoData) {
                userService.createStudent("Demo Student", "student@college.edu", "student123",
                        "CSE2023001", "CSE", 3);
                seedEvents(admin);
                log.info("Created demo student: student@college.edu / student123, plus sample events");
            }
        }
    }

    private void seedEvents(User admin) {
        LocalDate today = LocalDate.now();
        save(admin, "HackNight 2026", Category.TECHNICAL, "Main Auditorium",
                today.plusDays(7), 18, 12, 120,
                "A 12-hour overnight hackathon. Form teams of up to 4, build something cool, win prizes. Food and coffee provided.");
        save(admin, "Rhythm — Annual Cultural Fest", Category.CULTURAL, "Open Air Theatre",
                today.plusDays(14), 17, 5, 500,
                "Dance, music, drama and fashion show. Bring your friends for the biggest evening of the semester.");
        save(admin, "Inter-Department Football Cup", Category.SPORTS, "College Ground",
                today.plusDays(10), 8, 9, 60,
                "Knockout football tournament between departments. Register individually; teams are formed by department.");
        save(admin, "Git & GitHub Workshop", Category.WORKSHOP, "Lab 204",
                today.plusDays(3), 14, 3, 40,
                "Hands-on workshop covering branches, pull requests and collaboration. Bring your laptop.");
        save(admin, "Careers in AI — Guest Seminar", Category.SEMINAR, "Seminar Hall 1",
                today.plusDays(5), 11, 2, 150,
                "An industry speaker talks about roles in AI, how to prepare, and what recruiters look for.");
        save(admin, "Freshers' Orientation", Category.OTHER, "Main Auditorium",
                today.minusDays(20), 10, 3, 300,
                "Welcome session for first-year students with the faculty and student council.");
    }

    private void save(User admin, String title, Category category, String venue,
                      LocalDate date, int startHour, int durationHours, int capacity, String description) {
        Event e = new Event();
        e.setTitle(title);
        e.setCategory(category);
        e.setVenue(venue);
        e.setDescription(description);
        LocalDateTime start = LocalDateTime.of(date, LocalTime.of(startHour, 0));
        e.setStartDateTime(start);
        e.setEndDateTime(start.plusHours(durationHours));
        e.setRegistrationDeadline(start.minusDays(1));
        e.setCapacity(capacity);
        e.setCreatedBy(admin);
        eventRepository.save(e);
    }
}
