package at.htl.api;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class CheckInResourceTest {

    @Test
    void checkInAndCheckOut() {
        int id = given()
                .contentType("application/json")
                .body(Map.of("memberId", 6))
                .when().post("/api/checkins")
                .then()
                .statusCode(201)
                .body("checkOutTime", nullValue())
                .extract().path("id");

        // zweimal einchecken geht nicht
        given()
                .contentType("application/json")
                .body(Map.of("memberId", 6))
                .when().post("/api/checkins")
                .then()
                .statusCode(400);

        given().when().put("/api/checkins/" + id + "/checkout")
                .then().statusCode(200)
                .body("checkOutTime", notNullValue());

        given().when().put("/api/checkins/" + id + "/checkout")
                .then().statusCode(400);
    }

    @Test
    void checkInWithoutMembershipReturns400() {
        given()
                .contentType("application/json")
                .body(Map.of("memberId", 7))
                .when().post("/api/checkins")
                .then()
                .statusCode(400);
    }
}
