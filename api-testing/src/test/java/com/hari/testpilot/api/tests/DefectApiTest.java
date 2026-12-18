package com.hari.testpilot.api.tests;

import com.hari.testpilot.api.base.BaseApiTest;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/** Defects CRUD and bug-life-cycle status update API tests. */
public class DefectApiTest extends BaseApiTest {

    private Map<String, Object> defectBody(String title, String status) {
        Map<String, Object> body = new HashMap<>();
        body.put("title", title);
        body.put("description", "Raised by REST Assured API test");
        body.put("module", "Login");
        body.put("severity", "Major");
        body.put("priority", "High");
        body.put("status", status);
        body.put("reportedBy", "Hari Gowri Gari");
        return body;
    }

    @Test(description = "Raise a defect and move it through the bug life cycle")
    public void verifyDefectLifecycle() {
        String title = "API [Login] Error message not clear " + uniqueSuffix();
        Number id = given().spec(authSpec(adminToken()))
                .body(defectBody(title, "New"))
                .when().post("/api/defects")
                .then().statusCode(anyOf(is(200), is(201)))
                .body("title", equalTo(title))
                .body("severity", equalTo("Major"))
                .body("status", equalTo("New"))
                .extract().path("id");

        // Bug life cycle: New -> Assigned -> Open -> Fixed -> Retest -> Closed
        for (String status : new String[]{"Assigned", "Open", "Fixed", "Retest", "Closed"}) {
            given().spec(authSpec(adminToken()))
                    .body(defectBody(title, status))
                    .when().put("/api/defects/" + id)
                    .then().statusCode(200)
                    .body("status", equalTo(status));
        }

        given().spec(authSpec(adminToken()))
                .when().get("/api/defects/" + id)
                .then().statusCode(200)
                .body("status", equalTo("Closed"));

        given().spec(authSpec(adminToken()))
                .when().delete("/api/defects/" + id)
                .then().statusCode(anyOf(is(200), is(204)));
    }

    @Test(description = "List defects returns pagination shape and supports search")
    public void verifyDefectPaginationAndSearch() {
        given().spec(authSpec(adminToken()))
                .queryParam("page", 0).queryParam("size", 5)
                .queryParam("sortBy", "id").queryParam("direction", "desc")
                .queryParam("search", "Login")
                .when().get("/api/defects")
                .then().statusCode(200)
                .time(lessThan(5000L))
                .body("content", notNullValue())
                .body("page", equalTo(0))
                .body("size", equalTo(5))
                .body("totalElements", greaterThanOrEqualTo(0))
                .body("totalPages", greaterThanOrEqualTo(0));
    }

    @Test(description = "Negative: raise defect with empty title returns 400")
    public void verifyDefectValidation() {
        given().spec(authSpec(adminToken()))
                .body(defectBody("", "New"))
                .when().post("/api/defects")
                .then().statusCode(400);
    }
}
