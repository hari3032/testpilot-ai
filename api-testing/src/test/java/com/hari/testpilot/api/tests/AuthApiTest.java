package com.hari.testpilot.api.tests;

import com.hari.testpilot.api.base.BaseApiTest;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/** Authentication, JWT and role-permission API tests. */
public class AuthApiTest extends BaseApiTest {

    @Test(description = "Login with valid admin credentials returns token and user")
    public void verifyLoginSuccess() {
        given().spec(jsonSpec())
                .body(Map.of("email", "admin@testpilot.local", "password", "Admin@123"))
                .when().post("/api/auth/login")
                .then().statusCode(200)
                .time(lessThan(5000L))
                .body("token", notNullValue())
                .body("token", not(emptyString()))
                .body("user.email", equalTo("admin@testpilot.local"))
                .body("user.role", equalTo("ADMIN"));
    }

    /** Data-driven: every seeded demo account can log in with its role. */
    @DataProvider(name = "demoAccounts")
    public Object[][] demoAccounts() {
        return new Object[][]{
                {"admin@testpilot.local", "Admin@123", "ADMIN"},
                {"lead@testpilot.local", "Lead@123", "QA_LEAD"},
                {"tester@testpilot.local", "Tester@123", "TESTER"},
                {"dev@testpilot.local", "Dev@123", "DEVELOPER"}
        };
    }

    @Test(dataProvider = "demoAccounts",
            description = "Data-driven: all demo accounts log in with expected role")
    public void verifyDemoAccountLogin(String email, String password, String role) {
        given().spec(jsonSpec())
                .body(Map.of("email", email, "password", password))
                .when().post("/api/auth/login")
                .then().statusCode(200)
                .body("token", not(emptyString()))
                .body("user.role", equalTo(role));
    }

    @Test(description = "Negative: login with wrong password returns 401")
    public void verifyLoginFailure() {
        given().spec(jsonSpec())
                .body(Map.of("email", "admin@testpilot.local", "password", "Wrong@123"))
                .when().post("/api/auth/login")
                .then().statusCode(401);
    }

    @Test(description = "Register a new user returns token and user")
    public void verifyRegister() {
        String email = "api.tester." + uniqueSuffix() + "@testpilot.local";
        Map<String, Object> body = new HashMap<>();
        body.put("name", "API Tester");
        body.put("email", email);
        body.put("password", "Tester@123");
        body.put("role", "TESTER");

        given().spec(jsonSpec()).body(body)
                .when().post("/api/auth/register")
                .then().statusCode(anyOf(is(200), is(201)))
                .body("token", not(emptyString()))
                .body("user.email", equalTo(email));
    }

    @Test(description = "GET /api/auth/me with Bearer token returns current user")
    public void verifyMeWithToken() {
        given().spec(authSpec(adminToken()))
                .when().get("/api/auth/me")
                .then().statusCode(200)
                .body("email", equalTo("admin@testpilot.local"))
                .body("role", equalTo("ADMIN"));
    }

    @Test(description = "Negative: GET /api/auth/me without token returns 401")
    public void verifyMeWithoutToken() {
        given().spec(jsonSpec())
                .when().get("/api/auth/me")
                .then().statusCode(401);
    }

    @Test(description = "Negative: protected endpoint without token returns 401")
    public void verifyProtectedEndpointWithoutToken() {
        given().spec(jsonSpec())
                .when().get("/api/projects")
                .then().statusCode(401);
    }

    @Test(description = "Role check: TESTER cannot delete a project (403)")
    public void verifyTesterCannotDeleteProject() {
        // Arrange: admin creates a throwaway project.
        Number projectId = given().spec(authSpec(adminToken()))
                .body(Map.of("name", "Role Check Project " + uniqueSuffix(),
                        "description", "Created by AuthApiTest for role check",
                        "owner", "Hari Gowri Gari", "status", "Active"))
                .when().post("/api/projects")
                .then().statusCode(anyOf(is(200), is(201)))
                .extract().path("id");

        // Act + Assert: TESTER delete is forbidden.
        given().spec(authSpec(testerToken()))
                .when().delete("/api/projects/" + projectId)
                .then().statusCode(403);

        // Cleanup: admin deletes it so repeated runs stay clean.
        given().spec(authSpec(adminToken()))
                .when().delete("/api/projects/" + projectId)
                .then().statusCode(anyOf(is(200), is(204)));
    }
}
