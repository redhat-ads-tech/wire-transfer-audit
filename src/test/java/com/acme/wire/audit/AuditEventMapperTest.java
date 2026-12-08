package com.acme.wire.audit;

import org.json.JSONObject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuditEventMapperTest {

    @Test
    void testToJsonRoundTrip() {
        AuditEvent event = new AuditEvent("ev-001", "WIRE_INITIATED", "api-gateway",
                "Wire transfer initiated for $50,000",
                "{\"amount\":50000,\"currency\":\"USD\",\"recipient\":\"ACME Corp\"}");

        JSONObject json = AuditEventMapper.toJson(event);
        assertEquals("ev-001", json.getString("id"));
        assertEquals("WIRE_INITIATED", json.getString("type"));
        assertEquals("api-gateway", json.getString("source"));
        assertTrue(json.has("metadata"));
        assertEquals(50000, json.getJSONObject("metadata").getInt("amount"));

        AuditEvent restored = AuditEventMapper.fromJson(json);
        assertEquals(event.getId(), restored.getId());
        assertEquals(event.getType(), restored.getType());
        assertEquals(event.getSource(), restored.getSource());
    }

    @Test
    void testToJsonWithNestedMetadata() {
        String metadata = "{\"transfer\":{\"details\":{\"bank\":\"First National\",\"routing\":\"021000021\"}},\"audit\":{\"level\":\"INFO\"}}";
        AuditEvent event = new AuditEvent("ev-002", "WIRE_APPROVED", "compliance-engine",
                "Wire approved by compliance check", metadata);

        JSONObject json = AuditEventMapper.toJson(event);
        JSONObject meta = json.getJSONObject("metadata");
        assertEquals("First National", meta.getJSONObject("transfer").getJSONObject("details").getString("bank"));
        assertEquals("INFO", meta.getJSONObject("audit").getString("level"));
    }

    @Test
    void testSummary() {
        var events = java.util.List.of(
                new AuditEvent("1", "WIRE_INITIATED", "gw", "desc1", null),
                new AuditEvent("2", "WIRE_APPROVED", "compliance", "desc2", null),
                new AuditEvent("3", "WIRE_INITIATED", "gw", "desc3", null));

        JSONObject summary = AuditEventMapper.summary(events);
        assertEquals(3, summary.getInt("totalEvents"));
        assertEquals("WIRE_INITIATED", summary.getString("latestType"));
        assertEquals(2, summary.getJSONObject("countByType").getInt("WIRE_INITIATED"));
        assertEquals(1, summary.getJSONObject("countByType").getInt("WIRE_APPROVED"));
    }

    @Test
    void testFromJsonWithoutMetadata() {
        JSONObject obj = new JSONObject();
        obj.put("id", "ev-003");
        obj.put("type", "WIRE_CANCELLED");
        obj.put("source", "user-portal");
        obj.put("description", "User cancelled wire");

        AuditEvent event = AuditEventMapper.fromJson(obj);
        assertEquals("ev-003", event.getId());
        assertNull(event.getMetadata());
    }
}
