package com.college.events.entity;

/** Derived status of an event. Only "cancelled" is stored; the rest come from dates. */
public enum EventStatus {
    UPCOMING("Upcoming", "text-bg-primary"),
    ONGOING("Ongoing", "text-bg-success"),
    COMPLETED("Completed", "text-bg-secondary"),
    CANCELLED("Cancelled", "text-bg-danger");

    private final String label;
    private final String badgeClass;

    EventStatus(String label, String badgeClass) {
        this.label = label;
        this.badgeClass = badgeClass;
    }

    public String getLabel() {
        return label;
    }

    public String getBadgeClass() {
        return badgeClass;
    }
}
