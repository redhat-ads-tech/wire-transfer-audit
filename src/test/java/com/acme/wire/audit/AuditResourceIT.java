package com.acme.wire.audit;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.*;

@QuarkusTest
class AuditResourceIT {

    @Test
    void testListEmpty() {
        given()
                .when().get("/api/audit")
                .then()
                .statusCode(200)
                .body("$.size()", is(0));
    }

    @Test
    void testCreateAndRetrieve() {
        String body = """
                {
                    "type": "WIRE_INITIATED",
                    "source": "api-gateway",
                    "description": "Wire transfer initiated",
                    "metadata": "{\\"amount\\":25000}"
                }
                """;

        String id = given()
                .contentType("application/json")
                .body(body)
                .when().post("/api/audit")
                .then()
                .statusCode(201)
                .body("type", is("WIRE_INITIATED"))
                .body("id", notNullValue())
                .extract().path("id");

        given()
                .when().get("/api/audit/" + id)
                .then()
                .statusCode(200)
                .body("type", is("WIRE_INITIATED"))
                .body("source", is("api-gateway"));
    }

    @Test
    void testSummary() {
        given()
                .when().get("/api/audit/summary")
                .then()
                .statusCode(200)
                .body(containsString("totalEvents"));
    }

    @Test
    void testNotFound() {
        given()
                .when().get("/api/audit/nonexistent-id")
                .then()
                .statusCode(404);
    }
}
