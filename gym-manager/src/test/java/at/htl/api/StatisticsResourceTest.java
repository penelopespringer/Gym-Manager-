package at.htl.api;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class StatisticsResourceTest {

    @Test
    void activeMembersHavingMinCheckIns() {
        given()
                .when().get("/api/statistics/active-members?min=5")
                .then()
                .statusCode(200)
                .body("[0].memberId", is(1))
                .body("checkInCount", everyItem(greaterThanOrEqualTo(5)));
    }

    @Test
    void trainerUtilizationContainsTrainerWithoutCourses() {
        given()
                .when().get("/api/statistics/trainer-utilization")
                .then()
                .statusCode(200)
                .body("size()", is(5))
                .body("find { it.trainerId == 5 }.sessionCount", is(0));
    }

    @Test
    void revenuePerMonth() {
        given()
                .when().get("/api/statistics/revenue")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0))
                .body("[0].month", matchesPattern("\\d{4}-\\d{2}"));
    }
}
