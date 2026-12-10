package com.college.events.service;

import com.college.events.entity.Event;
import com.college.events.entity.Registration;
import com.college.events.entity.RegistrationStatus;
import com.college.events.entity.User;
import com.college.events.exception.BusinessException;
import com.college.events.exception.NotFoundException;
import com.college.events.repository.EventRepository;
import com.college.events.repository.RegistrationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final EventRepository eventRepository;

    public RegistrationService(RegistrationRepository registrationRepository, EventRepository eventRepository) {
        this.registrationRepository = registrationRepository;
        this.eventRepository = eventRepository;
    }

    /**
     * FR-15. Runs in one transaction with the event row locked, and re-checks the seat
     * count inside it, so the last seat can't be double-booked.
     */
    @Transactional
    public Registration register(User user, Long eventId) {
        Event event = eventRepository.findByIdForUpdate(eventId)
                .orElseThrow(() -> new NotFoundException("Event not found"));

        if (user.isAdmin()) throw new BusinessException("Admins can't register for events.");
        if (event.isCancelled()) throw new BusinessException("This event has been cancelled.");
        if (event.isStarted()) throw new BusinessException("This event has already started.");
        if (event.isDeadlinePassed()) throw new BusinessException("Registration is closed for this event.");

        Optional<Registration> existing = registrationRepository.findByUserAndEvent(user, event);
        if (existing.isPresent() && existing.get().isActive()) {
            throw new BusinessException("You're already registered for this event.");
        }

        long taken = registrationRepository.countByEventAndStatus(event, RegistrationStatus.REGISTERED);
        if (taken >= event.getCapacity()) throw new BusinessException("Sorry, this event is full.");

        // Re-registering after a cancel reuses the same row (unique user+event constraint).
        Registration reg = existing.orElseGet(Registration::new);
        reg.setUser(user);
        reg.setEvent(event);
        reg.setStatus(RegistrationStatus.REGISTERED);
        reg.setAttended(false);
        reg.setRegisteredAt(LocalDateTime.now());
        return registrationRepository.save(reg);
    }

    /** FR-16: allowed any time before the event starts; the seat frees up immediately. */
    @Transactional
    public void cancel(User user, Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new NotFoundException("Event not found"));
        Registration reg = registrationRepository.findByUserAndEvent(user, event)
                .filter(Registration::isActive)
                .orElseThrow(() -> new BusinessException("You aren't registered for this event."));
        if (event.isStarted()) throw new BusinessException("You can't cancel after the event has started.");
        reg.setStatus(RegistrationStatus.CANCELLED);
        registrationRepository.save(reg);
    }

    public Optional<Registration> findActive(User user, Event event) {
        return registrationRepository.findByUserAndEvent(user, event).filter(Registration::isActive);
    }

    public List<Registration> myRegistrations(User user) {
        return registrationRepository.findByUserAndStatusOrderByEventStartDateTimeAsc(user, RegistrationStatus.REGISTERED);
    }

    public List<Registration> forEvent(Event event) {
        return registrationRepository.findByEventAndStatusOrderByRegisteredAtAsc(event, RegistrationStatus.REGISTERED);
    }

    public long countActive() {
        return registrationRepository.countByStatus(RegistrationStatus.REGISTERED);
    }

    /** FR-19: ticked registrations become attended, unticked ones don't. */
    @Transactional
    public void saveAttendance(Event event, Collection<Long> attendedIds) {
        Set<Long> ids = attendedIds == null ? Set.of() : new HashSet<>(attendedIds);
        for (Registration reg : forEvent(event)) {
            reg.setAttended(ids.contains(reg.getId()));
        }
    }

    /** FR-20 */
    public String exportCsv(Event event) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        StringBuilder sb = new StringBuilder("Name,Roll Number,Email,Department,Year,Registered At,Attended\n");
        for (Registration r : forEvent(event)) {
            User u = r.getUser();
            sb.append(csv(u.getName())).append(',')
              .append(csv(u.getRollNumber())).append(',')
              .append(csv(u.getEmail())).append(',')
              .append(csv(u.getDepartment())).append(',')
              .append(u.getYear() == null ? "" : u.getYear()).append(',')
              .append(r.getRegisteredAt().format(fmt)).append(',')
              .append(r.isAttended() ? "Yes" : "No").append('\n');
        }
        return sb.toString();
    }

    private static String csv(String value) {
        if (value == null) return "";
        String v = value;
        // stop spreadsheet apps from treating a cell as a formula
        if (!v.isEmpty() && "=+-@".indexOf(v.charAt(0)) >= 0) v = "'" + v;
        if (v.contains(",") || v.contains("\"") || v.contains("\n")) {
            v = "\"" + v.replace("\"", "\"\"") + "\"";
        }
        return v;
    }
}
