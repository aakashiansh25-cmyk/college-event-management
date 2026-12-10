package com.college.events.service;

import com.college.events.dto.EventForm;
import com.college.events.dto.EventView;
import com.college.events.entity.Category;
import com.college.events.entity.Event;
import com.college.events.entity.RegistrationStatus;
import com.college.events.entity.User;
import com.college.events.exception.BusinessException;
import com.college.events.exception.NotFoundException;
import com.college.events.repository.EventRepository;
import com.college.events.repository.RegistrationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BindingResult;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final RegistrationRepository registrationRepository;
    private final FileStorageService fileStorage;

    public EventService(EventRepository eventRepository,
                        RegistrationRepository registrationRepository,
                        FileStorageService fileStorage) {
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
        this.fileStorage = fileStorage;
    }

    // ---------- reading ----------

    /**
     * Event listing with filters.
     * status: "upcoming" (not yet ended, the default), "completed", or "all".
     */
    public List<EventView> search(Category category, String q, String status) {
        List<Event> events = eventRepository.search(category, q == null ? "" : q.trim());
        Map<Long, Long> counts = activeCounts();
        return events.stream()
                .filter(e -> switch (status == null ? "upcoming" : status) {
                    case "completed" -> e.isEnded();
                    case "all" -> true;
                    default -> !e.isEnded();
                })
                .map(e -> new EventView(e, counts.getOrDefault(e.getId(), 0L)))
                .toList();
    }

    public Event get(Long id) {
        return eventRepository.findById(id).orElseThrow(() -> new NotFoundException("Event not found"));
    }

    public EventView view(Event event) {
        return new EventView(event, activeCount(event));
    }

    public long activeCount(Event event) {
        return registrationRepository.countByEventAndStatus(event, RegistrationStatus.REGISTERED);
    }

    public List<EventView> allForAdmin() {
        Map<Long, Long> counts = activeCounts();
        return eventRepository.findAllByOrderByStartDateTimeDesc().stream()
                .map(e -> new EventView(e, counts.getOrDefault(e.getId(), 0L)))
                .toList();
    }

    public List<EventView> nextFiveUpcoming() {
        Map<Long, Long> counts = activeCounts();
        return eventRepository.findTop5ByCancelledFalseAndStartDateTimeAfterOrderByStartDateTimeAsc(LocalDateTime.now())
                .stream()
                .map(e -> new EventView(e, counts.getOrDefault(e.getId(), 0L)))
                .toList();
    }

    public long countAll() {
        return eventRepository.count();
    }

    public long countUpcoming() {
        return eventRepository.countByCancelledFalseAndStartDateTimeAfter(LocalDateTime.now());
    }

    private Map<Long, Long> activeCounts() {
        Map<Long, Long> map = new HashMap<>();
        for (Object[] row : registrationRepository.countActiveByEvent()) {
            map.put((Long) row[0], (Long) row[1]);
        }
        return map;
    }

    // ---------- validation (FR-10 + capacity rule) ----------

    /** Adds field errors for rules that span several fields. eventId is null when creating. */
    public void validate(EventForm form, BindingResult result, Long eventId) {
        if (form.getStartDateTime() != null && form.getEndDateTime() != null
                && !form.getEndDateTime().isAfter(form.getStartDateTime())) {
            result.rejectValue("endDateTime", "end.before.start", "End must be after the start");
        }
        if (form.getStartDateTime() != null && form.getRegistrationDeadline() != null
                && form.getRegistrationDeadline().isAfter(form.getStartDateTime())) {
            result.rejectValue("registrationDeadline", "deadline.after.start",
                    "Deadline must be on or before the start");
        }
        if (eventId != null && form.getCapacity() != null) {
            long registered = activeCount(get(eventId));
            if (form.getCapacity() < registered) {
                result.rejectValue("capacity", "capacity.too.low",
                        "Capacity can't be lower than the " + registered + " students already registered");
            }
        }
    }

    // ---------- writing ----------

    @Transactional
    public Event create(EventForm form, MultipartFile poster, User admin) {
        Event event = new Event();
        apply(form, event);
        event.setCreatedBy(admin);
        event.setPosterPath(fileStorage.storePoster(poster));
        return eventRepository.save(event);
    }

    @Transactional
    public Event update(Long id, EventForm form, MultipartFile poster) {
        Event event = get(id);
        apply(form, event);
        String newPoster = fileStorage.storePoster(poster);
        if (newPoster != null) {
            fileStorage.delete(event.getPosterPath());
            event.setPosterPath(newPoster);
        }
        return eventRepository.save(event);
    }

    @Transactional
    public void cancel(Long id) {
        Event event = get(id);
        event.setCancelled(true);
        eventRepository.save(event);
    }

    /** FR-9: only events with zero active registrations can be deleted. */
    @Transactional
    public void delete(Long id) {
        Event event = get(id);
        if (activeCount(event) > 0) {
            throw new BusinessException("This event has registrations, so it can't be deleted. Cancel it instead.");
        }
        registrationRepository.deleteByEvent(event); // leftover cancelled registrations
        fileStorage.delete(event.getPosterPath());
        eventRepository.delete(event);
    }

    private void apply(EventForm form, Event event) {
        event.setTitle(form.getTitle().trim());
        event.setDescription(form.getDescription());
        event.setCategory(form.getCategory());
        event.setVenue(form.getVenue().trim());
        event.setStartDateTime(form.getStartDateTime());
        event.setEndDateTime(form.getEndDateTime());
        event.setRegistrationDeadline(form.getRegistrationDeadline());
        event.setCapacity(form.getCapacity());
    }
}
