package com.hari.testpilot.api.tests;

import com.hari.testpilot.api.base.BaseApiTest;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/** Reports and activity/audit API tests. */
public class ReportsApiTest extends BaseApiTest {

    @Test(description = "Reports summary returns 200 with a non-empty body")
    public void verifyReportsSummary() {
        given().spec(authSpec(adminToken()))
                .when().get("/api/reports/summary")
                .then().statusCode(200)
                .time(lessThan(5000L))
                .body(not(emptyString()));
    }

    /** Data-driven: every report endpoint responds successfully. */
    @DataProvider(name = "reportEndpoints")
    public Object[][] reportEndpoints() {
        return new Object[][]{
                {"/api/reports/module-pass-rate"},
                {"/api/reports/defect-ageing"},
                {"/api/reports/execution-trend"},
                {"/api/reports/severity-distribution"}
        };
    }

    @Test(dataProvider = "reportEndpoints",
            description = "Data-driven: report endpoint returns 200")
    public void verifyReportEndpoint(String endpoint) {
        given().spec(authSpec(adminToken()))
                .when().get(endpoint)
                .then().statusCode(200)
                .time(lessThan(5000L))
                .body(not(emptyString()));
    }

    @Test(description = "Activity/audit feed returns 200")
    public void verifyActivityFeed() {
        given().spec(authSpec(adminToken()))
                .when().get("/api/activity")
                .then().statusCode(200)
                .time(lessThan(5000L))
                .body(not(emptyString()));
    }

    @Test(description = "Negative: reports without token return 401")
    public void verifyReportsWithoutToken() {
        given().spec(jsonSpec())
                .when().get("/api/reports/summary")
                .then().statusCode(401);
    }
}
