package com.fulfilment.application.monolith.products;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.core.IsNot.not;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class ProductEndpointTest {

  @Test
  public void testCrudProduct() {
    final String path = "product";

    // List all, should have all 3 products the database has initially:
    given()
        .when()
        .get(path)
        .then()
        .statusCode(200)
        .body(containsString("TONSTAD"), containsString("KALLAX"), containsString("BESTÅ"));

    // Delete the TONSTAD:
    given().when().delete(path + "/1").then().statusCode(204);

    // List all, TONSTAD should be missing now:
    given()
        .when()
        .get(path)
        .then()
        .statusCode(200)
        .body(not(containsString("TONSTAD")), containsString("KALLAX"), containsString("BESTÅ"));
  }

  @Test
  public void testCreateAndGetProduct() {
    int id =
        given()
            .contentType(ContentType.JSON)
            .body("{\"name\":\"TSTP-CREATE\",\"description\":\"desc\",\"stock\":4}")
            .when()
            .post("product")
            .then()
            .statusCode(201)
            .extract()
            .path("id");

    given()
        .when()
        .get("product/" + id)
        .then()
        .statusCode(200)
        .body("name", equalTo("TSTP-CREATE"))
        .body("stock", equalTo(4));
  }

  @Test
  public void testCreateWithIdSetReturns422() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"id\":123,\"name\":\"TSTP-BAD\",\"stock\":1}")
        .when()
        .post("product")
        .then()
        .statusCode(422);
  }

  @Test
  public void testGetUnknownProductReturns404() {
    given().when().get("product/99999").then().statusCode(404);
  }

  @Test
  public void testUpdateProduct() {
    int id =
        given()
            .contentType(ContentType.JSON)
            .body("{\"name\":\"TSTP-UPD-A\",\"stock\":1}")
            .when()
            .post("product")
            .then()
            .statusCode(201)
            .extract()
            .path("id");

    given()
        .contentType(ContentType.JSON)
        .body("{\"name\":\"TSTP-UPD-B\",\"description\":\"updated\",\"stock\":9}")
        .when()
        .put("product/" + id)
        .then()
        .statusCode(200)
        .body("name", equalTo("TSTP-UPD-B"))
        .body("stock", equalTo(9));
  }

  @Test
  public void testUpdateWithoutNameReturns422() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"stock\":1}")
        .when()
        .put("product/2")
        .then()
        .statusCode(422);
  }

  @Test
  public void testUpdateUnknownProductReturns404() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"name\":\"TSTP-GHOST\",\"stock\":1}")
        .when()
        .put("product/99999")
        .then()
        .statusCode(404);
  }

  @Test
  public void testDeleteUnknownProductReturns404() {
    given().when().delete("product/99999").then().statusCode(404);
  }
}
