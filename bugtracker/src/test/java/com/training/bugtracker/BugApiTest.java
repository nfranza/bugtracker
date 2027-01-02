package com.training.bugtracker;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.aspectj.lang.annotation.Before;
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

    @Test
    void openBugCannotBeClosedDirectly() {
        // 1. create a bug and keep its id
        int id = given().contentType(ContentType.JSON)
                .body("""
                        {"title":"Text overflow", "severity":"LOW"}""")
                .when().post("/bugs")
                .then().statusCode(200)
                .extract().path("id");

        // 2. try to close it, expect a refusal
        given().queryParam("value", "CLOSED")
                .when().patch("/bugs/{id}/status", id)
                .then().statusCode(409);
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
        int id = given().contentType(ContentType.JSON)
                .body("""
                        {"title":"Text overflow", "severity":"LOW"}""")
                .when().post("/bugs")
                .then().statusCode(200)
                .extract().path("id");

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

    private int createClosedBug() {
        int id = given().contentType(ContentType.JSON)
                .body("""
                        {"title":"Text overflow", "severity":"LOW"}""")
                .when().post("/bugs")
                .then().statusCode(200)
                .extract().path("id");

        given().queryParam("value", "IN_PROGRESS")
                .when().patch("/bugs/{id}/status", id)
                .then().statusCode(200);

        given().queryParam("value", "CLOSED")
                .when().patch("/bugs/{id}/status", id)
                .then().statusCode(200);

        return id;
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


}
