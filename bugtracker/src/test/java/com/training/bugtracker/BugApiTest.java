package com.training.bugtracker;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class BugApiTest {
    @LocalServerPort
    int port;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
    }

    //HELPER METHODS
    private int createOpenBug() {
        return given().contentType(ContentType.JSON)
                .body("""
                        {"title":"Text overflow", "severity":"LOW"}""")
                .when().post("/bugs")
                .then().statusCode(200)
                .extract().path("id");
    }

    private int createClosedBug() {
        int id = createOpenBug();

        given().queryParam("value", "IN_PROGRESS")
                .when().patch("/bugs/{id}/status", id)
                .then().statusCode(200);

        given().queryParam("value", "CLOSED")
                .when().patch("/bugs/{id}/status", id)
                .then().statusCode(200);

        return id;
    }


    @Test
    void openBugCannotBeClosedDirectly() {
        // 1. create a bug and keep its id
        int id = createOpenBug();

        // 2. try to close it, expect a refusal
        given().queryParam("value", "CLOSED")
                .when().patch("/bugs/{id}/status", id)
                .then().statusCode(409);

        given()
                .when().get("/bugs/{id}", id)
                .then().statusCode(200)
                .body("status", equalTo("OPEN"));
    }

    @Test
    void invalidNameIsRejected() {
        given().contentType(ContentType.JSON)
                .body("""
                        {"title":"", "severity":"LOW"}""")
                .when().post("/bugs")
                .then().statusCode(400);
    }

    @Test
    void idNotFound() {
        given()
                .when().get("/bugs/{id}", 9999)
                .then().statusCode(404);
    }

    @Test
    void legitimateEvolutionOfBug() {
        int id = createOpenBug();

        // 2. try to close it, expect a refusal
        given().queryParam("value", "IN_PROGRESS")
                .when().patch("/bugs/{id}/status", id)
                .then().statusCode(200)
                .body("status", equalTo("IN_PROGRESS"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"TOMATO", "", "low"})
    void invalidSeveritiesAreRejected(String severity) {
        given().contentType(ContentType.JSON)
                .body("""
                        {"title":"Text overflow", "severity":"%s"}""".formatted(severity))
                .when().post("/bugs")
                .then().statusCode(400);
    }

    @ParameterizedTest
    @ValueSource(strings = {"LOW", "MEDIUM", "HIGH"})
    void validSeveritiesAreOK(String severity) {
        given().contentType(ContentType.JSON)
                .body("""
                        {"title":"Text overflow", "severity":"%s"}""".formatted(severity))
                .when().post("/bugs")
                .then().statusCode(200)
                .body("severity", equalTo(severity));
    }

    @Test
    void missingSeverityIsRejected() {
        given().contentType(ContentType.JSON)
                .body("""
                        {"title":"Text overflow"}""")
                .when().post("/bugs")
                .then().statusCode(400);
    }

    @Test
    void closedBugsCanBeReopened() {
        int id = createClosedBug();

        given().queryParam("value", "OPEN")
                .when().patch("/bugs/{id}/status", id)
                .then().statusCode(200)
                .body("status", equalTo("OPEN"));
    }

    @Test
    void closedBugsMustBeOpenedAgainBeforeProgressing() {
        int id = createClosedBug();

        given().queryParam("value", "IN_PROGRESS")
                .when().patch("/bugs/{id}/status", id)
                .then().statusCode(409);

        given()
                .when().get("/bugs/{id}", id)
                .then().statusCode(200)
                .body("status", equalTo("CLOSED"));
    }

    @Test
    void garbageStatusIsRejected() {
        int id = createOpenBug();

        given().queryParam("value", "BANANA")
                .when().patch("/bugs/{id}/status", id)
                .then().statusCode(409);

        given()
                .when().get("/bugs/{id}", id)
                .then().statusCode(200)
                .body("status", equalTo("OPEN"));
    }

    @Test
    void missingBugCannotBeProgressed() {
        given().queryParam("value", "IN_PROGRESS")
                .when().patch("/bugs/{id}/status", 9999)
                .then().statusCode(404);
    }

    @Test
    void illegitimateEvolutionOfBugIsStopped() {
        int id = createOpenBug();

        given().queryParam("value", "IN_PROGRESS")
                .when().patch("/bugs/{id}/status", id)
                .then().statusCode(200)
                .body("status", equalTo("IN_PROGRESS"));

        given().queryParam("value", "OPEN")
                .when().patch("/bugs/{id}/status", id)
                .then().statusCode(409);

        given()
                .when().get("/bugs/{id}", id)
                .then().statusCode(200)
                .body("status", equalTo("IN_PROGRESS"));
    }

}
