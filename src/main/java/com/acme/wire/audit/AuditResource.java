package com.acme.wire.audit;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/api/audit")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuditResource {

    @Inject
    AuditService service;

    @GET
    public List<AuditEvent> list() {
        return service.getAllEvents();
    }

    @POST
    public Response create(AuditEvent event) {
        AuditEvent created = service.addEvent(event);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @GET
    @Path("/{id}")
    public Response get(@PathParam("id") String id) {
        AuditEvent event = service.getEvent(id);
        if (event == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(event).build();
    }

    @GET
    @Path("/summary")
    public String summary() {
        return AuditEventMapper.summary(service.getAllEvents()).toString();
    }
}
