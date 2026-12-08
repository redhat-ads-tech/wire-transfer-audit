package com.acme.wire.audit;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class AuditEventMapper {

    public static JSONObject toJson(AuditEvent event) {
        JSONObject obj = new JSONObject();
        obj.put("id", event.getId());
        obj.put("timestamp", event.getTimestamp());
        obj.put("type", event.getType());
        obj.put("source", event.getSource());
        obj.put("description", event.getDescription());
        if (event.getMetadata() != null && !event.getMetadata().isEmpty()) {
            obj.put("metadata", new JSONObject(event.getMetadata()));
        }
        return obj;
    }

    public static AuditEvent fromJson(JSONObject obj) {
        AuditEvent event = new AuditEvent();
        event.setId(obj.optString("id", null));
        event.setTimestamp(obj.optString("timestamp", null));
        event.setType(obj.optString("type", null));
        event.setSource(obj.optString("source", null));
        event.setDescription(obj.optString("description", null));
        if (obj.has("metadata")) {
            event.setMetadata(obj.getJSONObject("metadata").toString());
        }
        return event;
    }

    public static JSONArray toJsonArray(List<AuditEvent> events) {
        JSONArray arr = new JSONArray();
        for (AuditEvent event : events) {
            arr.put(toJson(event));
        }
        return arr;
    }

    public static List<AuditEvent> fromJsonArray(String jsonArrayStr) {
        JSONArray arr = new JSONArray(jsonArrayStr);
        List<AuditEvent> events = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            events.add(fromJson(arr.getJSONObject(i)));
        }
        return events;
    }

    public static JSONObject summary(List<AuditEvent> events) {
        JSONObject summary = new JSONObject();
        summary.put("totalEvents", events.size());
        if (!events.isEmpty()) {
            AuditEvent latest = events.get(events.size() - 1);
            summary.put("latestType", latest.getType());
            summary.put("latestTimestamp", latest.getTimestamp());
            summary.put("latestSource", latest.getSource());
        }
        JSONObject byType = new JSONObject();
        for (AuditEvent e : events) {
            String t = e.getType() != null ? e.getType() : "unknown";
            byType.put(t, byType.optInt(t, 0) + 1);
        }
        summary.put("countByType", byType);
        return summary;
    }
}
