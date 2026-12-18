package com.hari.testpilot.api.tests;

import com.hari.testpilot.api.base.BaseApiTest;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/** Test Cases CRUD, pagination and search API tests. */
public class TestCaseApiTest extends BaseApiTest {

    private Map<String, Object> testCaseBody(String title, String status) {
        Map<String, Object> body = new HashMap<>();
        body.put("title", title);
        body.put("module", "Login");
        body.put("type", "Functional");
        body.put("priority", "High");
        body.put("status", status);
        body.put("steps", "1. Open login page 2. Enter valid credentials 3. Click Login");
        body.put("expectedResult", "User is logged in and dashboard is shown");
        return body;
    }

    @Test(description = "Create, update status, then delete a test case")
    public void verifyTestCaseCrud() {
        String title = "API Verify login " + uniqueSuffix();
        Number id = given().spec(authSpec(adminToken()))
                .body(testCaseBody(title, "Not Run"))
                .when().post("/api/test-cases")
                .then().statusCode(anyOf(is(200), is(201)))
                .body("title", equalTo(title))
                .body("status", equalTo("Not Run"))
                .extract().path("id");

        given().spec(authSpec(adminToken()))
                .body(testCaseBody(title, "Pass"))
                .when().put("/api/test-cases/" + id)
                .then().statusCode(200)
                .body("status", equalTo("Pass"));

        given().spec(authSpec(adminToken()))
                .when().get("/api/test-cases/" + id)
                .then().statusCode(200)
                .body("title", equalTo(title));

        given().spec(authSpec(adminToken()))
                .when().delete("/api/test-cases/" + id)
                .then().statusCode(anyOf(is(200), is(204)));
    }

    @Test(description = "List test cases returns pagination shape")
    public void verifyTestCasePagination() {
        given().spec(authSpec(adminToken()))
                .queryParam("page", 0).queryParam("size", 10)
                .queryParam("sortBy", "id").queryParam("direction", "asc")
                .when().get("/api/test-cases")
                .then().statusCode(200)
                .time(lessThan(5000L))
                .body("content", notNullValue())
                .body("page", equalTo(0))
                .body("size", equalTo(10))
                .body("totalElements", greaterThanOrEqualTo(0))
                .body("totalPages", greaterThanOrEqualTo(0));
    }

    @Test(description = "Search test cases by keyword")
    public void verifyTestCaseSearch() {
        String keyword = "Checkout" + uniqueSuffix();
        Number id = given().spec(authSpec(adminToken()))
                .body(testCaseBody("Verify " + keyword + " flow", "Not Run"))
                .when().post("/api/test-cases")
                .then().statusCode(anyOf(is(200), is(201)))
                .extract().path("id");

        given().spec(authSpec(adminToken()))
                .queryParam("search", keyword)
                .when().get("/api/test-cases")
                .then().statusCode(200)
                .body("content.title", hasItem(containsString(keyword)));

        given().spec(authSpec(adminToken()))
                .when().delete("/api/test-cases/" + id)
                .then().statusCode(anyOf(is(200), is(204)));
    }

    @Test(description = "Negative: create test case with empty title returns 400")
    public void verifyTestCaseValidation() {
        given().spec(authSpec(adminToken()))
                .body(testCaseBody("", "Not Run"))
                .when().post("/api/test-cases")
                .then().statusCode(400);
    }
}
