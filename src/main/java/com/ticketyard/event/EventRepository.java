package com.ticketyard.event;

import com.ticketyard.common.NotFoundException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class EventRepository {

    private final Map<String, Event> events = new ConcurrentHashMap<>();

    public Event save(Event event) {
        events.put(event.getId(), event);
        return event;
    }

    public Event get(String id) {
        Event event = events.get(id);
        if (event == null) {
            throw new NotFoundException("Event", id);
        }
        return event;
    }
}
