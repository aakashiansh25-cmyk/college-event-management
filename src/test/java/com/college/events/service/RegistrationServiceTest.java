package com.college.events.service;

import com.college.events.entity.Category;
import com.college.events.entity.Event;
import com.college.events.entity.Registration;
import com.college.events.entity.RegistrationStatus;
import com.college.events.entity.User;
import com.college.events.exception.BusinessException;
import com.college.events.repository.EventRepository;
import com.college.events.repository.RegistrationRepository;
import com.college.events.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Business-rule tests for registration (capacity, deadline, duplicates, cancel/re-register). */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.seed-demo-data=false",
        "app.upload-dir=target/test-uploads"
})
class RegistrationServiceTest {

    @Autowired RegistrationService registrationService;
    @Autowired UserService userService;
    @Autowired EventRepository eventRepository;
    @Autowired RegistrationRepository registrationRepository;
    @Autowired UserRepository userRepository;

    private User alice;
    private User bob;

    @BeforeEach
    void setUp() {
        registrationRepository.deleteAll();
        eventRepository.deleteAll();
        userRepository.deleteAll();
        alice = userService.createStudent("Alice", "alice@test.edu", "secret1", "R001", "CSE", 2);
        bob = userService.createStudent("Bob", "bob@test.edu", "secret1", "R002", "ECE", 3);
    }

    private Event event(int capacity, LocalDateTime start, LocalDateTime deadline, boolean cancelled) {
        Event e = new Event();
        e.setTitle("Test event");
        e.setCategory(Category.TECHNICAL);
        e.setVenue("Lab 1");
        e.setStartDateTime(start);
        e.setEndDateTime(start.plusHours(2));
        e.setRegistrationDeadline(deadline);
        e.setCapacity(capacity);
        e.setCancelled(cancelled);
        return eventRepository.save(e);
    }

    private Event openEvent(int capacity) {
        LocalDateTime start = LocalDateTime.now().plusDays(5);
        return event(capacity, start, start.minusDays(1), false);
    }

    private long activeCount(Event e) {
        return registrationRepository.countByEventAndStatus(e, RegistrationStatus.REGISTERED);
    }

    @Test
    void registerTakesASeat() {
        Event e = openEvent(10);
        registrationService.register(alice, e.getId());
        assertThat(activeCount(e)).isEqualTo(1);
    }

    @Test
    void cannotRegisterTwice() {
        Event e = openEvent(10);
        registrationService.register(alice, e.getId());
        assertThatThrownBy(() -> registrationService.register(alice, e.getId()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("already registered");
    }

    @Test
    void cannotRegisterWhenFull() {
        Event e = openEvent(1);
        registrationService.register(alice, e.getId());
        assertThatThrownBy(() -> registrationService.register(bob, e.getId()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("full");
        assertThat(activeCount(e)).isEqualTo(1);
    }

    @Test
    void cannotRegisterAfterDeadline() {
        LocalDateTime start = LocalDateTime.now().plusDays(2);
        Event e = event(10, start, LocalDateTime.now().minusHours(1), false);
        assertThatThrownBy(() -> registrationService.register(alice, e.getId()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("closed");
    }

    @Test
    void cannotRegisterForCancelledEvent() {
        LocalDateTime start = LocalDateTime.now().plusDays(2);
        Event e = event(10, start, start.minusDays(1), true);
        assertThatThrownBy(() -> registrationService.register(alice, e.getId()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("cancelled");
    }

    @Test
    void cancelFreesSeatAndReRegisterReusesSameRow() {
        Event e = openEvent(1);
        Registration first = registrationService.register(alice, e.getId());
        registrationService.cancel(alice, e.getId());
        assertThat(activeCount(e)).isZero();

        // the freed seat can be taken by someone else...
        registrationService.register(bob, e.getId());
        registrationService.cancel(bob, e.getId());

        // ...and re-registering reactivates the original row instead of inserting a duplicate
        Registration again = registrationService.register(alice, e.getId());
        assertThat(again.getId()).isEqualTo(first.getId());
        assertThat(activeCount(e)).isEqualTo(1);
    }
}
