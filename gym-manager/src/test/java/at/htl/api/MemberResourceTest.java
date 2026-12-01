package at.htl.api;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class MemberResourceTest {

    @Test
    void getAllReturnsSeededMembers() {
        given()
                .when().get("/api/members")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(15))
                .body("email", hasItem("lena.bauer@example.com"));
    }

    @Test
    void getUnknownMemberReturns404() {
        given()
                .when().get("/api/members/9999")
                .then()
                .statusCode(404);
    }

    @Test
    void createMemberReturnsCreated() {
        given()
                .contentType("application/json")
                .body(Map.of("firstName", "Karl", "lastName", "Neu", "email", "karl.neu@example.com",
                        "street", "Testweg 1", "zip", "4020", "city", "Linz"))
                .when().post("/api/members")
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("city", is("Linz"));
    }

    @Test
    void createMemberWithDuplicateEmailReturns400() {
        given()
                .contentType("application/json")
                .body(Map.of("firstName", "Lena", "lastName", "Doppelt", "email", "lena.bauer@example.com"))
                .when().post("/api/members")
                .then()
                .statusCode(400);
    }

    @Test
    void createMemberWithoutNameReturns400() {
        given()
                .contentType("application/json")
                .body(Map.of("lastName", "OhneVorname", "email", "ohne@example.com"))
                .when().post("/api/members")
                .then()
                .statusCode(400);
    }

    @Test
    void updateMemberChangesAddress() {
        given()
                .contentType("application/json")
                .body(Map.of("city", "Wels", "zip", "4600"))
                .when().put("/api/members/12")
                .then()
                .statusCode(200)
                .body("city", is("Wels"))
                .body("zip", is("4600"))
                .body("street", is("Hofgasse 12"));
    }

    @Test
    void deleteMemberRemovesIt() {
        int id = given()
                .contentType("application/json")
                .body(Map.of("firstName", "Weg", "lastName", "Damit", "email", "weg.damit@example.com"))
                .when().post("/api/members")
                .then().statusCode(201)
                .extract().path("id");

        given().when().delete("/api/members/" + id).then().statusCode(204);
        given().when().get("/api/members/" + id).then().statusCode(404);
    }

    @Test
    void getBookingsOfMember() {
        given()
                .when().get("/api/members/1/bookings")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0))
                .body("memberId", everyItem(is(1)));
    }
}
