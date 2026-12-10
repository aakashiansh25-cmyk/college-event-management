package com.college.events.entity;

public enum Category {
    TECHNICAL("Technical", "bi-cpu"),
    CULTURAL("Cultural", "bi-music-note-beamed"),
    SPORTS("Sports", "bi-trophy"),
    WORKSHOP("Workshop", "bi-tools"),
    SEMINAR("Seminar", "bi-mic"),
    OTHER("Other", "bi-stars");

    private final String label;
    private final String icon;

    Category(String label, String icon) {
        this.label = label;
        this.icon = icon;
    }

    public String getLabel() {
        return label;
    }

    /** Bootstrap Icons class used on cards without a poster. */
    public String getIcon() {
        return icon;
    }

    /** CSS class for the coloured category chip (see app.css). */
    public String getCssClass() {
        return "chip-" + name().toLowerCase();
    }
}
