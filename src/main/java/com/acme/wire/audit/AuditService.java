package com.acme.wire.audit;

import jakarta.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

@ApplicationScoped
public class AuditService {

    private final List<AuditEvent> events = new CopyOnWriteArrayList<>();

    public AuditEvent addEvent(AuditEvent event) {
        if (event.getId() == null || event.getId().isEmpty()) {
            event.setId(UUID.randomUUID().toString().substring(0, 8));
        }
        events.add(event);
        return event;
    }

    public List<AuditEvent> getAllEvents() {
        return Collections.unmodifiableList(new ArrayList<>(events));
    }

    public AuditEvent getEvent(String id) {
        return events.stream()
                .filter(e -> id.equals(e.getId()))
                .findFirst()
                .orElse(null);
    }
}
