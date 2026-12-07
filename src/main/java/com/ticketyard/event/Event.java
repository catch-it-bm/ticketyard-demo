package com.ticketyard.event;

import java.time.Instant;

public class Event {

    private final String id;
    private final String name;
    private final String venueId;
    private final EventType type;
    private final AgePolicy agePolicy;
    private Instant doorsOpen;
    private EventStatus status = EventStatus.ON_SALE;
    private Instant statusChangedAt;

    public Event(String id, String name, String venueId, EventType type, AgePolicy agePolicy, Instant doorsOpen) {
        this.id = id;
        this.name = name;
        this.venueId = venueId;
        this.type = type;
        this.agePolicy = agePolicy;
        this.doorsOpen = doorsOpen;
    }

    public void postpone(Instant newDoorsOpen, Instant announcedAt) {
        this.doorsOpen = newDoorsOpen;
        this.status = EventStatus.POSTPONED;
        this.statusChangedAt = announcedAt;
    }

    public void cancel(Instant announcedAt) {
        this.status = EventStatus.CANCELLED;
        this.statusChangedAt = announcedAt;
    }

    public boolean isFestival() {
        return type == EventType.FESTIVAL;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getVenueId() { return venueId; }
    public EventType getType() { return type; }
    public AgePolicy getAgePolicy() { return agePolicy; }
    public Instant getDoorsOpen() { return doorsOpen; }
    public EventStatus getStatus() { return status; }
    public Instant getStatusChangedAt() { return statusChangedAt; }
}
