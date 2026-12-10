package com.college.events.dto;

import com.college.events.entity.Event;

/** An event plus its live registration count, for cards and tables. */
public class EventView {

    private final Event event;
    private final long registered;

    public EventView(Event event, long registered) {
        this.event = event;
        this.registered = registered;
    }

    public Event getEvent() {
        return event;
    }

    public long getRegistered() {
        return registered;
    }

    public long getSeatsLeft() {
        return Math.max(0, event.getCapacity() - registered);
    }

    public int getFillPercent() {
        if (event.getCapacity() == null || event.getCapacity() == 0) return 0;
        return (int) Math.min(100, Math.round(registered * 100.0 / event.getCapacity()));
    }
}
