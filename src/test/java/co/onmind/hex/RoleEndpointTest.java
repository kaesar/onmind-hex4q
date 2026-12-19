package co.onmind.hex;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;

@QuarkusTest
public class RoleEndpointTest {

    @Test
    public void testListRoles() {
        given()
          .when().get("/api/v1/roles")
          .then()
             .statusCode(200)
             .body("size()", is(3));
    }

    @Test
    public void testGetRoleById() {
        given()
          .when().get("/api/v1/roles/1")
          .then()
             .statusCode(200)
             .body("name", is("ADMIN"));
    }
}
