package com.fulfilment.application.monolith.stores;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.mockito.InjectSpy;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class StoreEndpointTest {

  @InjectSpy LegacyStoreManagerGateway legacyStoreManagerGateway;

  @Inject Event<StoreEvent> storeEvent;

  @Test
  public void testCreateStorePropagatesToLegacySystemAfterCommit() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"name\":\"TST-ST-CREATE\",\"quantityProductsInStock\":7}")
        .when()
        .post("store")
        .then()
        .statusCode(201);

    verify(legacyStoreManagerGateway)
        .createStoreOnLegacySystem(argThat(store -> "TST-ST-CREATE".equals(store.name)));
  }

  @Test
  public void testUpdateStorePropagatesCommittedStateToLegacySystem() {
    long id =
        ((Number)
                given()
                    .contentType(ContentType.JSON)
                    .body("{\"name\":\"TST-ST-UPD-A\",\"quantityProductsInStock\":1}")
                    .when()
                    .post("store")
                    .then()
                    .statusCode(201)
                    .extract()
                    .path("id"))
            .longValue();

    given()
        .contentType(ContentType.JSON)
        .body("{\"name\":\"TST-ST-UPD-B\",\"quantityProductsInStock\":2}")
        .when()
        .put("store/" + id)
        .then()
        .statusCode(200);

    // the legacy system must receive the managed entity's committed state, not the raw payload
    verify(legacyStoreManagerGateway)
        .updateStoreOnLegacySystem(
            argThat(store -> "TST-ST-UPD-B".equals(store.name) && store.id == id));
  }

  @Test
  public void testRolledBackTransactionNeverReachesLegacySystem() {
    Store store = new Store("TST-ST-ROLLBACK");

    assertThrows(
        RuntimeException.class,
        () ->
            QuarkusTransaction.requiringNew()
                .run(
                    () -> {
                      storeEvent.fire(new StoreEvent(store, StoreEvent.Type.CREATED));
                      throw new RuntimeException("boom, transaction rolls back");
                    }));

    verify(legacyStoreManagerGateway, never()).createStoreOnLegacySystem(any());

    // sanity check: the same event fired in a committing transaction does arrive
    QuarkusTransaction.requiringNew()
        .run(() -> storeEvent.fire(new StoreEvent(store, StoreEvent.Type.CREATED)));

    verify(legacyStoreManagerGateway).createStoreOnLegacySystem(store);
  }

  @Test
  public void testPatchAppliesOnlyFieldsProvidedInRequest() {
    long id =
        ((Number)
                given()
                    .contentType(ContentType.JSON)
                    .body("{\"name\":\"TST-ST-PATCH-A\",\"quantityProductsInStock\":5}")
                    .when()
                    .post("store")
                    .then()
                    .statusCode(201)
                    .extract()
                    .path("id"))
            .longValue();

    // stock is not part of the patch request, so it must keep its current value
    given()
        .contentType(ContentType.JSON)
        .body("{\"name\":\"TST-ST-PATCH-B\"}")
        .when()
        .patch("store/" + id)
        .then()
        .statusCode(200);

    given()
        .when()
        .get("store/" + id)
        .then()
        .statusCode(200)
        .body("name", org.hamcrest.CoreMatchers.equalTo("TST-ST-PATCH-B"))
        .body("quantityProductsInStock", org.hamcrest.CoreMatchers.equalTo(5));
  }

  @Test
  public void testCreateWithIdSetReturns422() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"id\":123,\"name\":\"TST-ST-BAD\",\"quantityProductsInStock\":1}")
        .when()
        .post("store")
        .then()
        .statusCode(422);
  }

  @Test
  public void testUpdateUnknownStoreReturns404() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"name\":\"TST-ST-GHOST\",\"quantityProductsInStock\":1}")
        .when()
        .put("store/99999")
        .then()
        .statusCode(404);

    verify(legacyStoreManagerGateway, never()).updateStoreOnLegacySystem(any());
  }

  @Test
  public void testUpdateWithoutNameReturns422() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"quantityProductsInStock\":1}")
        .when()
        .put("store/1")
        .then()
        .statusCode(422);
  }

  @Test
  public void testGetUnknownStoreReturns404() {
    given().when().get("store/99999").then().statusCode(404);
  }

  @Test
  public void testDeleteStore() {
    long id =
        ((Number)
                given()
                    .contentType(ContentType.JSON)
                    .body("{\"name\":\"TST-ST-DELETE\",\"quantityProductsInStock\":1}")
                    .when()
                    .post("store")
                    .then()
                    .statusCode(201)
                    .extract()
                    .path("id"))
            .longValue();

    given().when().delete("store/" + id).then().statusCode(204);
    given().when().get("store/" + id).then().statusCode(404);
  }

  @Test
  public void testDeleteUnknownStoreReturns404() {
    given().when().delete("store/99999").then().statusCode(404);
  }

  @Test
  public void testPatchUnknownStoreReturns404() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"name\":\"TST-ST-GHOST\"}")
        .when()
        .patch("store/99999")
        .then()
        .statusCode(404);
  }

  @Test
  public void testPatchWithoutNameReturns422() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"quantityProductsInStock\":3}")
        .when()
        .patch("store/1")
        .then()
        .statusCode(422);
  }
}
