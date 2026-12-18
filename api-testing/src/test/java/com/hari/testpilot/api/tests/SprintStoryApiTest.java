package com.hari.testpilot.api.tests;

import com.hari.testpilot.api.base.BaseApiTest;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Sprints and Stories (sprint board) API tests.
 * Story fields assumed from the API contract: title, description, status,
 * priority, storyPoints, sprintId. Adjust field names here if the backend
 * DTO differs - see api-testing/README.md.
 */
public class SprintStoryApiTest extends BaseApiTest {

    @Test(description = "Create sprint and story, then move story across the board")
    public void verifySprintStoryAndMove() {
        Map<String, Object> sprint = new HashMap<>();
        sprint.put("name", "Sprint API " + uniqueSuffix());
        sprint.put("goal", "Verify sprint board APIs");
        sprint.put("status", "Active");

        Number sprintId = given().spec(authSpec(adminToken())).body(sprint)
                .when().post("/api/sprints")
                .then().statusCode(anyOf(is(200), is(201)))
                .body("name", equalTo(sprint.get("name")))
                .extract().path("id");

        Map<String, Object> story = new HashMap<>();
        story.put("title", "As a tester I can move stories " + uniqueSuffix());
        story.put("description", "Created by REST Assured API test");
        story.put("status", "TODO");
        story.put("priority", "High");
        story.put("storyPoints", 3);
        story.put("sprintId", sprintId);

        Number storyId = given().spec(authSpec(adminToken())).body(story)
                .when().post("/api/stories")
                .then().statusCode(anyOf(is(200), is(201)))
                .body("title", equalTo(story.get("title")))
                .extract().path("id");

        // Move TODO -> IN_PROGRESS -> DONE via PATCH /api/stories/{id}/move
        for (String status : new String[]{"IN_PROGRESS", "DONE"}) {
            given().spec(authSpec(adminToken()))
                    .body(Map.of("status", status))
                    .when().patch("/api/stories/" + storyId + "/move")
                    .then().statusCode(200)
                    .body("status", equalTo(status));
        }

        given().spec(authSpec(adminToken()))
                .when().get("/api/stories/" + storyId)
                .then().statusCode(200)
                .body("status", equalTo("DONE"));

        // Cleanup
        given().spec(authSpec(adminToken()))
                .when().delete("/api/stories/" + storyId)
                .then().statusCode(anyOf(is(200), is(204)));
        given().spec(authSpec(adminToken()))
                .when().delete("/api/sprints/" + sprintId)
                .then().statusCode(anyOf(is(200), is(204)));
    }

    @Test(description = "List sprints and stories returns pagination shape")
    public void verifySprintStoryPagination() {
        given().spec(authSpec(adminToken()))
                .queryParam("page", 0).queryParam("size", 5)
                .when().get("/api/sprints")
                .then().statusCode(200)
                .body("content", notNullValue())
                .body("totalElements", greaterThanOrEqualTo(0));

        given().spec(authSpec(adminToken()))
                .queryParam("page", 0).queryParam("size", 5)
                .when().get("/api/stories")
                .then().statusCode(200)
                .time(lessThan(5000L))
                .body("content", notNullValue())
                .body("totalElements", greaterThanOrEqualTo(0));
    }
}
