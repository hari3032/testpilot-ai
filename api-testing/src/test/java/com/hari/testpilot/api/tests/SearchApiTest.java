package com.hari.testpilot.api.tests;

import com.hari.testpilot.api.base.BaseApiTest;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/** Global search API tests: GET /api/search?q= */
public class SearchApiTest extends BaseApiTest {

    @Test(description = "Global search returns 200 with results body")
    public void verifyGlobalSearch() {
        given().spec(authSpec(adminToken()))
                .queryParam("q", "login")
                .when().get("/api/search")
                .then().statusCode(200)
                .time(lessThan(5000L))
                .body(not(emptyString()));
    }

    @Test(description = "Search with no match still returns 200 (empty results)")
    public void verifySearchNoMatch() {
        given().spec(authSpec(adminToken()))
                .queryParam("q", "zzz-no-match-" + uniqueSuffix())
                .when().get("/api/search")
                .then().statusCode(200);
    }

    @Test(description = "Negative: global search without token returns 401")
    public void verifySearchWithoutToken() {
        given().spec(jsonSpec())
                .queryParam("q", "login")
                .when().get("/api/search")
                .then().statusCode(401);
    }
}
