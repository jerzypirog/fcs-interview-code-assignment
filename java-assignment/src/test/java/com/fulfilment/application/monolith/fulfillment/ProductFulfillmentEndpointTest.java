package com.fulfilment.application.monolith.fulfillment;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.notNullValue;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for the bonus Warehouse-Product-Store fulfillment feature. Shared fixtures (warehouses,
 * products) are created once; every test method uses its own store so the per-store constraints
 * cannot interfere between methods, whatever their execution order.
 */
@QuarkusTest
public class ProductFulfillmentEndpointTest {

  private static boolean fixturesCreated;
  private static final Map<String, Long> warehouses = new HashMap<>();
  private static final Map<String, Long> products = new HashMap<>();
  private static long archivedWarehouseId;

  @BeforeEach
  void setUpSharedFixtures() {
    if (fixturesCreated) {
      return;
    }
    // EINDHOVEN-001 (2 warehouses, cap 70) and ZWOLLE-002 (2 warehouses, cap 50) are
    // not used by any other test class
    warehouses.put("W1", createWarehouse("TSTF.001", "EINDHOVEN-001", 30));
    warehouses.put("W2", createWarehouse("TSTF.002", "EINDHOVEN-001", 30));
    warehouses.put("W3", createWarehouse("TSTF.003", "ZWOLLE-002", 25));
    warehouses.put("W4", createWarehouse("TSTF.004", "ZWOLLE-002", 25));

    // an archived warehouse must not be usable for fulfillment
    archivedWarehouseId = createWarehouse("TSTF.005", "HELMOND-001", 20);
    given().when().delete("warehouse/" + archivedWarehouseId).then().statusCode(204);

    for (String suffix : new String[] {"PA", "PB", "PC", "PD", "PE", "PF"}) {
      products.put(suffix, createProduct("TSTF-" + suffix));
    }
    fixturesCreated = true;
  }

  private static long createWarehouse(String buCode, String location, int capacity) {
    String id =
        given()
            .contentType(ContentType.JSON)
            .body(
                String.format(
                    "{\"businessUnitCode\":\"%s\",\"location\":\"%s\",\"capacity\":%d,\"stock\":0}",
                    buCode, location, capacity))
            .when()
            .post("warehouse")
            .then()
            .statusCode(201)
            .extract()
            .path("id");
    return Long.parseLong(id);
  }

  private static long createProduct(String name) {
    return ((Number)
            given()
                .contentType(ContentType.JSON)
                .body(String.format("{\"name\":\"%s\",\"stock\":1}", name))
                .when()
                .post("product")
                .then()
                .statusCode(201)
                .extract()
                .path("id"))
        .longValue();
  }

  private static long createStore(String name) {
    return ((Number)
            given()
                .contentType(ContentType.JSON)
                .body(String.format("{\"name\":\"%s\",\"quantityProductsInStock\":1}", name))
                .when()
                .post("store")
                .then()
                .statusCode(201)
                .extract()
                .path("id"))
        .longValue();
  }

  private static io.restassured.response.ValidatableResponse postFulfillment(
      long storeId, long productId, long warehouseId) {
    return given()
        .contentType(ContentType.JSON)
        .body(
            String.format(
                "{\"storeId\":%d,\"productId\":%d,\"warehouseId\":%d}",
                storeId, productId, warehouseId))
        .when()
        .post("fulfillment")
        .then();
  }

  @Test
  public void testCreateListAndDeleteFulfillment() {
    long store = createStore("TSTF-S-CRUD");
    long product = products.get("PF");
    long warehouse = warehouses.get("W1");

    long id =
        ((Number)
                postFulfillment(store, product, warehouse)
                    .statusCode(201)
                    .body("id", notNullValue())
                    .extract()
                    .path("id"))
            .longValue();

    given().when().get("fulfillment").then().statusCode(200).body(containsString("\"id\":" + id));

    // the same association cannot be created twice
    postFulfillment(store, product, warehouse).statusCode(409);

    given().when().delete("fulfillment/" + id).then().statusCode(204);
    given().when().delete("fulfillment/" + id).then().statusCode(404);
  }

  @Test
  public void testProductCannotBeFulfilledByMoreThanTwoWarehousesPerStore() {
    long store = createStore("TSTF-S-C1");
    long product = products.get("PA");

    postFulfillment(store, product, warehouses.get("W1")).statusCode(201);
    postFulfillment(store, product, warehouses.get("W2")).statusCode(201);

    postFulfillment(store, product, warehouses.get("W3"))
        .statusCode(400)
        .body("error", containsString("maximum of 2 warehouses"));
  }

  @Test
  public void testStoreCannotBeFulfilledByMoreThanThreeWarehouses() {
    long store = createStore("TSTF-S-C2");

    postFulfillment(store, products.get("PB"), warehouses.get("W1")).statusCode(201);
    postFulfillment(store, products.get("PC"), warehouses.get("W2")).statusCode(201);
    postFulfillment(store, products.get("PD"), warehouses.get("W3")).statusCode(201);

    postFulfillment(store, products.get("PE"), warehouses.get("W4"))
        .statusCode(400)
        .body("error", containsString("maximum of 3 warehouses"));

    // a warehouse already serving the store may still take another product
    postFulfillment(store, products.get("PE"), warehouses.get("W1")).statusCode(201);
  }

  @Test
  public void testWarehouseCannotStoreMoreThanFiveProductTypes() {
    long store = createStore("TSTF-S-C3");
    long warehouse = warehouses.get("W4");

    for (String suffix : new String[] {"PA", "PB", "PC", "PD", "PE"}) {
      postFulfillment(store, products.get(suffix), warehouse).statusCode(201);
    }

    postFulfillment(store, products.get("PF"), warehouse)
        .statusCode(400)
        .body("error", containsString("maximum of 5 product types"));
  }

  @Test
  public void testUnknownReferencesReturn404() {
    long store = createStore("TSTF-S-404");

    postFulfillment(99999, products.get("PA"), warehouses.get("W1")).statusCode(404);
    postFulfillment(store, 99999, warehouses.get("W1")).statusCode(404);
    postFulfillment(store, products.get("PA"), 99999).statusCode(404);

    // archived warehouses are not valid fulfillment units
    postFulfillment(store, products.get("PA"), archivedWarehouseId).statusCode(404);
  }

  @Test
  public void testMissingFieldsReturn422() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"storeId\":1}")
        .when()
        .post("fulfillment")
        .then()
        .statusCode(422);
  }
}
