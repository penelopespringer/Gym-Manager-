package at.htl.api;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class MembershipResourceTest {

    @Test
    void createBasicMembershipForMemberWithoutOne() {
        // Mia (15) hat noch keine Mitgliedschaft
        given()
                .contentType("application/json")
                .body(Map.of("memberId", 15, "type", "BASIC", "months", 3))
                .when().post("/api/memberships")
                .then()
                .statusCode(201)
                .body("type", is("BASIC"))
                .body("active", is(true));
    }

    @Test
    void createMembershipWhenAlreadyActiveReturns400() {
        given()
                .contentType("application/json")
                .body(Map.of("memberId", 1, "type", "PREMIUM", "months", 12))
                .when().post("/api/memberships")
                .then()
                .statusCode(400);
    }

    @Test
    void createStudentMembershipWithoutSchoolReturns400() {
        // Julia (7) hat nur eine abgelaufene Mitgliedschaft
        given()
                .contentType("application/json")
                .body(Map.of("memberId", 7, "type", "STUDENT", "months", 6))
                .when().post("/api/memberships")
                .then()
                .statusCode(400);
    }

    @Test
    void renewExtendsMembershipAndCreatesPayment() {
        int paymentsBefore = given().when().get("/api/memberships/2/payments")
                .then().statusCode(200).extract().path("size()");

        given()
                .contentType("application/json")
                .body(Map.of("months", 3))
                .when().put("/api/memberships/2/renew")
                .then()
                .statusCode(200)
                .body("id", is(2))
                .body("active", is(true));

        given().when().get("/api/memberships/2/payments")
                .then().statusCode(200)
                .body("size()", is(paymentsBefore + 1));
    }

    @Test
    void renewUnknownMembershipReturns404() {
        given()
                .contentType("application/json")
                .body(Map.of("months", 1))
                .when().put("/api/memberships/999/renew")
                .then()
                .statusCode(404);
    }

    @Test
    void expiringContainsMembershipEndingSoon() {
        // Sarah (5) Premium laeuft in 14 Tagen ab
        given()
                .when().get("/api/memberships/expiring?days=30")
                .then()
                .statusCode(200)
                .body("memberId", hasItem(5));
    }

    @Test
    void expiringCanFilterByType() {
        given()
                .when().get("/api/memberships/expiring?days=60&type=BASIC")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0))
                .body("type", everyItem(is("BASIC")));
    }
}
