package com.hari.testpilot.api.tests;

import com.hari.testpilot.api.base.BaseApiTest;
import org.testng.annotations.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * AI Insights API tests.
 * Every AI response carries a "mode" field (for example a live AI mode or
 * the built-in fallback mode), so tests assert the field is present rather
 * than asserting exact AI wording - relevance, not exact text.
 */
public class AiApiTest extends BaseApiTest {

    @Test(description = "AI chat answers and reports its mode (fallback-safe)")
    public void verifyAiChat() {
        given().spec(authSpec(adminToken()))
                .body(Map.of("message", "Explain bug life cycle"))
                .when().post("/api/ai/chat")
                .then().statusCode(200)
                .time(lessThan(10000L))
                .body("mode", notNullValue())
                .body("mode", not(emptyString()));
    }

    @Test(description = "Generate test cases from a requirement")
    public void verifyGenerateTestCases() {
        given().spec(authSpec(adminToken()))
                .body(Map.of("requirement",
                        "User can log in with email and password and reset a forgotten password"))
                .when().post("/api/ai/generate-test-cases")
                .then().statusCode(200)
                .time(lessThan(10000L))
                .body("mode", notNullValue())
                .body(not(emptyString()));
    }

    @Test(description = "Duplicate check for a test case title")
    public void verifyDuplicateCheck() {
        given().spec(authSpec(adminToken()))
                .body(Map.of("title", "Login page crashes with valid credentials",
                        "description", "Verify login with valid credentials shows blank screen"))
                .when().post("/api/ai/duplicate-check")
                .then().statusCode(200)
                .body("mode", notNullValue());
    }

    @Test(description = "Severity suggestion for a defect description")
    public void verifySeveritySuggestion() {
        given().spec(authSpec(adminToken()))
                .body(Map.of("title", "Checkout crashes on placing order",
                        "description", "App shows blank screen and order is lost"))
                .when().post("/api/ai/severity")
                .then().statusCode(200)
                .body("mode", notNullValue());
    }

    @Test(description = "Risky modules insight returns 200 with mode")
    public void verifyRiskyModules() {
        given().spec(authSpec(adminToken()))
                .when().get("/api/ai/risky-modules")
                .then().statusCode(200)
                .time(lessThan(10000L))
                .body(containsString("mode"));
    }

    @Test(description = "Sprint risk insight returns 200 with mode")
    public void verifySprintRisk() {
        given().spec(authSpec(adminToken()))
                .when().get("/api/ai/sprint-risk")
                .then().statusCode(200)
                .time(lessThan(10000L))
                .body(containsString("mode"));
    }
}
