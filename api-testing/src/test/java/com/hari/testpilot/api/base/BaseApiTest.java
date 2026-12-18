package com.hari.testpilot.api.base;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.BeforeClass;

import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * Base class for all API tests (REST Assured + TestNG).
 *
 * Base URI resolution order:
 *   1. system property  -DbaseUrl=http://localhost:8080
 *   2. environment variable BASE_URL
 *   3. default http://localhost:8080
 *
 * The backend must be running before executing this suite.
 * Demo accounts (seeded by the backend):
 *   admin@testpilot.local / Admin@123   (ADMIN)
 *   lead@testpilot.local  / Lead@123    (QA_LEAD)
 *   tester@testpilot.local/ Tester@123  (TESTER)
 *   dev@testpilot.local   / Dev@123     (DEVELOPER)
 */
public class BaseApiTest {

    protected static final String BASE_URL = resolveBaseUrl();

    private static String cachedAdminToken;

    private static String resolveBaseUrl() {
        String fromProperty = System.getProperty("baseUrl");
        if (fromProperty != null && !fromProperty.isBlank()) {
            return fromProperty;
        }
        String fromEnv = System.getenv("BASE_URL");
        if (fromEnv != null && !fromEnv.isBlank()) {
            return fromEnv;
        }
        return "http://localhost:8080";
    }

    @BeforeClass
    public void setUpBaseUri() {
        RestAssured.baseURI = BASE_URL;
        // Keep logs useful on failure without flooding the console.
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    /** JSON request specification without authentication. */
    protected RequestSpecification jsonSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(BASE_URL)
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .build();
    }

    /** JSON request specification carrying a Bearer JWT. */
    protected RequestSpecification authSpec(String token) {
        return new RequestSpecBuilder()
                .setBaseUri(BASE_URL)
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addHeader("Authorization", "Bearer " + token)
                .build();
    }

    /** Logs in and returns the JWT from the {token, user} response. */
    protected String login(String email, String password) {
        return given().spec(jsonSpec())
                .body(Map.of("email", email, "password", password))
                .when().post("/api/auth/login")
                .then().statusCode(200)
                .extract().path("token");
    }

    /** Admin token, fetched once and reused across the suite. */
    protected synchronized String adminToken() {
        if (cachedAdminToken == null) {
            cachedAdminToken = login("admin@testpilot.local", "Admin@123");
        }
        return cachedAdminToken;
    }

    protected String testerToken() {
        return login("tester@testpilot.local", "Tester@123");
    }

    /** Unique suffix so repeated runs never clash on names/emails. */
    protected static String uniqueSuffix() {
        return String.valueOf(System.currentTimeMillis());
    }
}
