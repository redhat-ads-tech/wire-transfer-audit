package com.acme.wire.audit;

import java.time.Instant;

public class AuditEvent {

    private String id;
    private String timestamp;
    private String type;
    private String source;
    private String description;
    private String metadata;

    public AuditEvent() {
        this.timestamp = Instant.now().toString();
    }

    public AuditEvent(String id, String type, String source, String description, String metadata) {
        this.id = id;
        this.timestamp = Instant.now().toString();
        this.type = type;
        this.source = source;
        this.description = description;
        this.metadata = metadata;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getMetadata() { return metadata; }
    public void setMetadata(String metadata) { this.metadata = metadata; }
}
