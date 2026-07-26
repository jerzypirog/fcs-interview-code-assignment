package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.CoreMatchers.notNullValue;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

/**
 * Endpoint tests for the Warehouse API. All test methods create their own warehouses (TST.* codes)
 * and are designed to pass in any execution order, since the seeded database is shared by every
 * QuarkusTest class.
 */
@QuarkusTest
public class WarehouseEndpointTest {

  private static final String PATH = "warehouse";

  private static String warehouseJson(String buCode, String location, int capacity, int stock) {
    return String.format(
        "{\"businessUnitCode\":\"%s\",\"location\":\"%s\",\"capacity\":%d,\"stock\":%d}",
        buCode, location, capacity, stock);
  }

  private static String create(String buCode, String location, int capacity, int stock) {
    return given()
        .contentType(ContentType.JSON)
        .body(warehouseJson(buCode, location, capacity, stock))
        .when()
        .post(PATH)
        .then()
        .statusCode(201)
        .body("id", notNullValue())
        .body("businessUnitCode", equalTo(buCode))
        .extract()
        .path("id");
  }

  @Test
  public void testListContainsSeededWarehouses() {
    given()
        .when()
        .get(PATH)
        .then()
        .statusCode(200)
        .body(containsString("MWH.001"), containsString("MWH.012"), containsString("MWH.023"));
  }

  @Test
  public void testCreateValidWarehouse() {
    create("TST.A02.001", "AMSTERDAM-002", 20, 5);
  }

  @Test
  public void testGetWarehouseById() {
    String id = create("TST.A02.002", "AMSTERDAM-002", 10, 2);

    given()
        .when()
        .get(PATH + "/" + id)
        .then()
        .statusCode(200)
        .body("businessUnitCode", equalTo("TST.A02.002"))
        .body("location", equalTo("AMSTERDAM-002"))
        .body("capacity", equalTo(10))
        .body("stock", equalTo(2));
  }

  @Test
  public void testGetUnknownWarehouseReturns404() {
    given().when().get(PATH + "/99999").then().statusCode(404);
  }

  @Test
  public void testGetWarehouseWithNonNumericIdReturns404() {
    given().when().get(PATH + "/abc").then().statusCode(404);
  }

  @Test
  public void testCreateWithBusinessUnitCodeAlreadyInUseReturns400() {
    given()
        .contentType(ContentType.JSON)
        .body(warehouseJson("MWH.012", "AMSTERDAM-001", 10, 0))
        .when()
        .post(PATH)
        .then()
        .statusCode(400)
        .body("error", containsString("already in use"));
  }

  @Test
  public void testCreateWithUnknownLocationReturns400() {
    given()
        .contentType(ContentType.JSON)
        .body(warehouseJson("TST.BAD.001", "NOWHERE-001", 10, 0))
        .when()
        .post(PATH)
        .then()
        .statusCode(400)
        .body("error", containsString("does not exist"));
  }

  @Test
  public void testCreateAtFullLocationReturns400() {
    // ZWOLLE-001 allows a single warehouse and the seeded MWH.001 already occupies it
    given()
        .contentType(ContentType.JSON)
        .body(warehouseJson("TST.BAD.002", "ZWOLLE-001", 10, 0))
        .when()
        .post(PATH)
        .then()
        .statusCode(400)
        .body("error", containsString("maximum number of warehouses"));
  }

  @Test
  public void testCreateExceedingLocationCapacityReturns400() {
    // AMSTERDAM-001 max capacity is 100 and at least 50 is already taken by MWH.012
    given()
        .contentType(ContentType.JSON)
        .body(warehouseJson("TST.BAD.003", "AMSTERDAM-001", 60, 0))
        .when()
        .post(PATH)
        .then()
        .statusCode(400)
        .body("error", containsString("exceeds the remaining capacity"));
  }

  @Test
  public void testCreateWithStockExceedingCapacityReturns400() {
    given()
        .contentType(ContentType.JSON)
        .body(warehouseJson("TST.BAD.004", "AMSTERDAM-002", 10, 20))
        .when()
        .post(PATH)
        .then()
        .statusCode(400)
        .body("error", containsString("exceeds the warehouse capacity"));
  }

  @Test
  public void testArchiveWarehouse() {
    String id = create("TST.A02.003", "AMSTERDAM-002", 10, 0);

    given().when().delete(PATH + "/" + id).then().statusCode(204);

    given().when().get(PATH + "/" + id).then().statusCode(404);
    given().when().get(PATH).then().statusCode(200).body(not(containsString("TST.A02.003")));
  }

  @Test
  public void testArchiveUnknownWarehouseReturns404() {
    given().when().delete(PATH + "/99999").then().statusCode(404);
  }

  @Test
  public void testReplaceWarehouse() {
    // seeded MWH.012 at AMSTERDAM-001 has stock 5; the replacement must carry the same stock
    given()
        .contentType(ContentType.JSON)
        .body(warehouseJson("ignored-by-path", "AMSTERDAM-001", 60, 5))
        .when()
        .post(PATH + "/MWH.012/replacement")
        .then()
        .statusCode(200)
        .body("businessUnitCode", equalTo("MWH.012"))
        .body("capacity", equalTo(60))
        .body("id", notNullValue());

    // still exactly one active MWH.012
    given().when().get(PATH).then().statusCode(200).body(containsString("MWH.012"));
  }

  @Test
  public void testReplaceUnknownBusinessUnitCodeReturns404() {
    given()
        .contentType(ContentType.JSON)
        .body(warehouseJson("NOPE.999", "AMSTERDAM-001", 10, 0))
        .when()
        .post(PATH + "/NOPE.999/replacement")
        .then()
        .statusCode(404);
  }

  @Test
  public void testReplaceWithStockMismatchReturns400() {
    // seeded MWH.023 has stock 27
    given()
        .contentType(ContentType.JSON)
        .body(warehouseJson("MWH.023", "TILBURG-001", 30, 10))
        .when()
        .post(PATH + "/MWH.023/replacement")
        .then()
        .statusCode(400)
        .body("error", containsString("does not match"));
  }

  @Test
  public void testReplaceWithCapacityBelowPreviousStockReturns400() {
    // seeded MWH.023 has stock 27, which a capacity of 20 cannot accommodate
    given()
        .contentType(ContentType.JSON)
        .body(warehouseJson("MWH.023", "TILBURG-001", 20, 27))
        .when()
        .post(PATH + "/MWH.023/replacement")
        .then()
        .statusCode(400)
        .body("error", containsString("cannot accommodate"));
  }
}
