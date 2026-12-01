package at.htl.api;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class BookingResourceTest {

    @Test
    void bookSessionWithFreeSpot() {
        // Anna (3, Student) bucht Body Pump Session 34
        given()
                .contentType("application/json")
                .body(Map.of("memberId", 3, "sessionId", 34))
                .when().post("/api/bookings")
                .then()
                .statusCode(201)
                .body("status", is("BOOKED"))
                .body("courseTitle", is("Body Pump"));

        // nochmal buchen geht nicht (Composite Key)
        given()
                .contentType("application/json")
                .body(Map.of("memberId", 3, "sessionId", 34))
                .when().post("/api/bookings")
                .then()
                .statusCode(400);
    }

    @Test
    void bookWithoutActiveMembershipReturns400() {
        // Julia (7) ist abgelaufen
        given()
                .contentType("application/json")
                .body(Map.of("memberId", 7, "sessionId", 34))
                .when().post("/api/bookings")
                .then()
                .statusCode(400);
    }

    @Test
    void bookPastSessionReturns400() {
        given()
                .contentType("application/json")
                .body(Map.of("memberId", 1, "sessionId", 1))
                .when().post("/api/bookings")
                .then()
                .statusCode(400);
    }

    @Test
    void bookUnknownSessionReturns404() {
        given()
                .contentType("application/json")
                .body(Map.of("memberId", 1, "sessionId", 9999))
                .when().post("/api/bookings")
                .then()
                .statusCode(404);
    }

    @Test
    void fullSessionGoesToWaitlistAndMovesUpAfterCancel() {
        // Session 45 ist voll, Lisa (13) kommt auf die Warteliste (hinter Sophie 11)
        given()
                .contentType("application/json")
                .body(Map.of("memberId", 13, "sessionId", 45))
                .when().post("/api/bookings")
                .then()
                .statusCode(201)
                .body("status", is("WAITLIST"));

        // Lena (1) storniert -> Sophie (11) rueckt nach
        given()
                .when().put("/api/bookings/1/45/cancel")
                .then()
                .statusCode(200)
                .body("status", is("CANCELLED"));

        given()
                .when().get("/api/sessions/45/bookings")
                .then()
                .statusCode(200)
                .body("find { it.memberId == 11 }.status", is("BOOKED"))
                .body("find { it.memberId == 13 }.status", is("WAITLIST"));
    }

    @Test
    void cancelUnknownBookingReturns404() {
        given()
                .when().put("/api/bookings/15/45/cancel")
                .then()
                .statusCode(404);
    }
}
