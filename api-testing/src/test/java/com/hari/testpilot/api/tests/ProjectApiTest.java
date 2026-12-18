package com.hari.testpilot.api.tests;

import com.hari.testpilot.api.base.BaseApiTest;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/** Projects CRUD, pagination shape and search API tests. */
public class ProjectApiTest extends BaseApiTest {

    private Map<String, Object> projectBody(String name) {
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("description", "Created by REST Assured API test");
        body.put("owner", "Hari Gowri Gari");
        body.put("status", "Active");
        return body;
    }

    private Number createProject(String name) {
        return given().spec(authSpec(adminToken())).body(projectBody(name))
                .when().post("/api/projects")
                .then().statusCode(anyOf(is(200), is(201)))
                .body("name", equalTo(name))
                .extract().path("id");
    }

    @Test(description = "Create then fetch a project by id")
    public void verifyCreateAndGetProject() {
        String name = "API Project " + uniqueSuffix();
        Number id = createProject(name);

        given().spec(authSpec(adminToken()))
                .when().get("/api/projects/" + id)
                .then().statusCode(200)
                .time(lessThan(5000L))
                .body("id", equalTo(id.intValue()))
                .body("name", equalTo(name))
                .body("status", equalTo("Active"));

        given().spec(authSpec(adminToken()))
                .when().delete("/api/projects/" + id)
                .then().statusCode(anyOf(is(200), is(204)));
    }

    @Test(description = "Update a project and verify the change")
    public void verifyUpdateProject() {
        Number id = createProject("API Project Update " + uniqueSuffix());
        Map<String, Object> update = projectBody("API Project Updated " + uniqueSuffix());
        update.put("status", "Completed");

        given().spec(authSpec(adminToken())).body(update)
                .when().put("/api/projects/" + id)
                .then().statusCode(200)
                .body("name", equalTo(update.get("name")))
                .body("status", equalTo("Completed"));

        given().spec(authSpec(adminToken()))
                .when().delete("/api/projects/" + id)
                .then().statusCode(anyOf(is(200), is(204)));
    }

    @Test(description = "List projects returns pagination shape")
    public void verifyProjectPaginationShape() {
        given().spec(authSpec(adminToken()))
                .queryParam("page", 0).queryParam("size", 5)
                .queryParam("sortBy", "id").queryParam("direction", "desc")
                .when().get("/api/projects")
                .then().statusCode(200)
                .time(lessThan(5000L))
                .body("content", notNullValue())
                .body("page", equalTo(0))
                .body("size", equalTo(5))
                .body("totalElements", greaterThanOrEqualTo(0))
                .body("totalPages", greaterThanOrEqualTo(0));
    }

    @Test(description = "Search projects by keyword returns only matches")
    public void verifyProjectSearch() {
        String keyword = "Searchable" + uniqueSuffix();
        Number id = createProject(keyword + " Project");

        given().spec(authSpec(adminToken()))
                .queryParam("search", keyword)
                .when().get("/api/projects")
                .then().statusCode(200)
                .body("totalElements", greaterThanOrEqualTo(1))
                .body("content.name", hasItem(containsString(keyword)));

        given().spec(authSpec(adminToken()))
                .when().delete("/api/projects/" + id)
                .then().statusCode(anyOf(is(200), is(204)));
    }

    @Test(description = "Negative: create project with empty name returns 400")
    public void verifyProjectValidation() {
        given().spec(authSpec(adminToken())).body(projectBody(""))
                .when().post("/api/projects")
                .then().statusCode(400);
    }

    @Test(description = "Negative: unknown project id returns 404")
    public void verifyProjectNotFound() {
        given().spec(authSpec(adminToken()))
                .when().get("/api/projects/99999999")
                .then().statusCode(404);
    }
}
