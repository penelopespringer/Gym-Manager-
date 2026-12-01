package at.htl.api;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class EquipmentResourceTest {

    @Test
    void reportAndResolveDefect() {
        int defectId = given()
                .contentType("application/json")
                .body(Map.of("description", "Display kaputt"))
                .when().post("/api/equipment/2/defects")
                .then()
                .statusCode(201)
                .body("resolved", is(false))
                .extract().path("id");

        given().when().get("/api/equipment")
                .then().statusCode(200)
                .body("find { it.id == 2 }.status", is("OUT_OF_ORDER"));

        given().when().put("/api/equipment/defects/" + defectId + "/resolve")
                .then().statusCode(200)
                .body("resolved", is(true));

        given().when().get("/api/equipment")
                .then().statusCode(200)
                .body("find { it.id == 2 }.status", is("AVAILABLE"));
    }

    @Test
    void openDefectsAreListed() {
        given().when().get("/api/equipment/defects")
                .then().statusCode(200)
                .body("equipmentId", hasItems(3, 6));
    }

    @Test
    void reportDefectForUnknownEquipmentReturns404() {
        given()
                .contentType("application/json")
                .body(Map.of("description", "gibts nicht"))
                .when().post("/api/equipment/999/defects")
                .then()
                .statusCode(404);
    }
}
