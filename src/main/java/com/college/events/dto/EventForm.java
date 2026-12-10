package com.college.events.dto;

import com.college.events.entity.Category;
import com.college.events.entity.Event;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

public class EventForm {

    // Format used by <input type="datetime-local">
    public static final String DATE_TIME_PATTERN = "yyyy-MM-dd'T'HH:mm";

    @NotBlank(message = "Title is required")
    @Size(max = 150, message = "Title can be at most 150 characters")
    private String title;

    @Size(max = 5000, message = "Description is too long")
    private String description;

    @NotNull(message = "Pick a category")
    private Category category;

    @NotBlank(message = "Venue is required")
    @Size(max = 150)
    private String venue;

    @NotNull(message = "Start date-time is required")
    @DateTimeFormat(pattern = DATE_TIME_PATTERN)
    private LocalDateTime startDateTime;

    @NotNull(message = "End date-time is required")
    @DateTimeFormat(pattern = DATE_TIME_PATTERN)
    private LocalDateTime endDateTime;

    @NotNull(message = "Registration deadline is required")
    @DateTimeFormat(pattern = DATE_TIME_PATTERN)
    private LocalDateTime registrationDeadline;

    @NotNull(message = "Capacity is required")
    @Min(value = 1, message = "Capacity must be at least 1")
    private Integer capacity;

    public static EventForm from(Event e) {
        EventForm f = new EventForm();
        f.setTitle(e.getTitle());
        f.setDescription(e.getDescription());
        f.setCategory(e.getCategory());
        f.setVenue(e.getVenue());
        f.setStartDateTime(e.getStartDateTime());
        f.setEndDateTime(e.getEndDateTime());
        f.setRegistrationDeadline(e.getRegistrationDeadline());
        f.setCapacity(e.getCapacity());
        return f;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }

    public LocalDateTime getStartDateTime() { return startDateTime; }
    public void setStartDateTime(LocalDateTime startDateTime) { this.startDateTime = startDateTime; }

    public LocalDateTime getEndDateTime() { return endDateTime; }
    public void setEndDateTime(LocalDateTime endDateTime) { this.endDateTime = endDateTime; }

    public LocalDateTime getRegistrationDeadline() { return registrationDeadline; }
    public void setRegistrationDeadline(LocalDateTime registrationDeadline) { this.registrationDeadline = registrationDeadline; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
}
