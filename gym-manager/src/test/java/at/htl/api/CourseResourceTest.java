package at.htl.api;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class CourseResourceTest {

    @Test
    void searchWithoutFilterReturnsAll() {
        given()
                .when().get("/api/courses")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(8));
    }

    @Test
    void searchByTitleAndLevel() {
        given()
                .when().get("/api/courses?title=yoga&level=ADVANCED")
                .then()
                .statusCode(200)
                .body("size()", is(1))
                .body("[0].title", is("Power Yoga"));
    }

    @Test
    void searchByTrainer() {
        given()
                .when().get("/api/courses?trainerId=3")
                .then()
                .statusCode(200)
                .body("trainerId", everyItem(is(3)));
    }

    @Test
    void createCourseAndAddSession() {
        int courseId = given()
                .contentType("application/json")
                .body(Map.of("title", "Zumba", "level", "BEGINNER", "maxParticipants", 15,
                        "trainerId", 3, "categoryId", 3))
                .when().post("/api/courses")
                .then().statusCode(201)
                .extract().path("id");

        String day = LocalDate.now().plusDays(60).toString();
        given()
                .contentType("application/json")
                .body(Map.of("roomId", 1, "startTime", day + "T10:00:00", "endTime", day + "T11:00:00"))
                .when().post("/api/courses/" + courseId + "/sessions")
                .then()
                .statusCode(201)
                .body("courseTitle", is("Zumba"))
                .body("roomName", is("Kursraum A"));

        // gleicher Raum, ueberschneidende Zeit -> 400
        given()
                .contentType("application/json")
                .body(Map.of("roomId", 1, "startTime", day + "T10:30:00", "endTime", day + "T11:30:00"))
                .when().post("/api/courses/" + courseId + "/sessions")
                .then()
                .statusCode(400);

        given().when().get("/api/courses/" + courseId + "/sessions")
                .then().statusCode(200).body("size()", is(1));
    }

    @Test
    void addSessionInTooSmallRoomReturns400() {
        // Body Pump (6) hat max 20, Yoga-Studio (5) nur 10 Plaetze
        String day = LocalDate.now().plusDays(70).toString();
        given()
                .contentType("application/json")
                .body(Map.of("roomId", 5, "startTime", day + "T10:00:00", "endTime", day + "T11:00:00"))
                .when().post("/api/courses/6/sessions")
                .then()
                .statusCode(400);
    }

    @Test
    void deleteCourse() {
        int courseId = given()
                .contentType("application/json")
                .body(Map.of("title", "Loeschkurs", "level", "BEGINNER", "maxParticipants", 5,
                        "trainerId", 1, "categoryId", 2))
                .when().post("/api/courses")
                .then().statusCode(201)
                .extract().path("id");

        given().when().delete("/api/courses/" + courseId).then().statusCode(204);
        given().when().get("/api/courses/" + courseId).then().statusCode(404);
    }

    @Test
    void spotsShowsFullSession() {
        // Rueckenfit Session 45 ist voll (3 von 3)
        given()
                .when().get("/api/sessions/spots?courseId=8")
                .then()
                .statusCode(200)
                .body("find { it.sessionId == 45 }.freeSpots", is(0));
    }
}
