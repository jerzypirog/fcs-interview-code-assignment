package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fulfilment.application.monolith.location.LocationGateway;
import com.fulfilment.application.monolith.warehouses.domain.exceptions.WarehouseValidationException;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import org.junit.jupiter.api.Test;

public class CreateWarehouseUseCaseTest {

  private final InMemoryWarehouseStore store = new InMemoryWarehouseStore();
  private final CreateWarehouseUseCase useCase =
      new CreateWarehouseUseCase(store, new LocationGateway());

  private static Warehouse warehouse(String buCode, String location, int capacity, int stock) {
    Warehouse warehouse = new Warehouse();
    warehouse.businessUnitCode = buCode;
    warehouse.location = location;
    warehouse.capacity = capacity;
    warehouse.stock = stock;
    return warehouse;
  }

  @Test
  public void testCreateValidWarehouseShouldStoreIt() {
    Warehouse newWarehouse = warehouse("MWH.100", "AMSTERDAM-001", 50, 20);

    useCase.create(newWarehouse);

    assertEquals(1, store.rows.size());
    assertNotNull(newWarehouse.id);
    assertNotNull(newWarehouse.createdAt);
    assertEquals("MWH.100", store.rows.get(0).businessUnitCode);
  }

  @Test
  public void testCreateWithBusinessUnitCodeAlreadyInUseShouldFail() {
    useCase.create(warehouse("MWH.100", "AMSTERDAM-001", 30, 10));

    WarehouseValidationException exception =
        assertThrows(
            WarehouseValidationException.class,
            () -> useCase.create(warehouse("MWH.100", "AMSTERDAM-002", 30, 10)));

    assertTrue(exception.getMessage().contains("already in use"));
    assertEquals(1, store.rows.size());
  }

  @Test
  public void testCreateWithUnknownLocationShouldFail() {
    assertThrows(
        WarehouseValidationException.class,
        () -> useCase.create(warehouse("MWH.100", "UNKNOWN-999", 30, 10)));

    assertTrue(store.rows.isEmpty());
  }

  @Test
  public void testCreateWhenLocationAlreadyHasMaxNumberOfWarehousesShouldFail() {
    // ZWOLLE-001 allows a single warehouse
    useCase.create(warehouse("MWH.100", "ZWOLLE-001", 30, 10));

    WarehouseValidationException exception =
        assertThrows(
            WarehouseValidationException.class,
            () -> useCase.create(warehouse("MWH.101", "ZWOLLE-001", 10, 5)));

    assertTrue(exception.getMessage().contains("maximum number of warehouses"));
  }

  @Test
  public void testCreateWhenLocationCapacityWouldBeExceededShouldFail() {
    // AMSTERDAM-001 allows 5 warehouses but only 100 total capacity
    useCase.create(warehouse("MWH.100", "AMSTERDAM-001", 50, 10));

    WarehouseValidationException exception =
        assertThrows(
            WarehouseValidationException.class,
            () -> useCase.create(warehouse("MWH.101", "AMSTERDAM-001", 60, 10)));

    assertTrue(exception.getMessage().contains("exceeds the remaining capacity"));
  }

  @Test
  public void testCreateWithStockExceedingCapacityShouldFail() {
    WarehouseValidationException exception =
        assertThrows(
            WarehouseValidationException.class,
            () -> useCase.create(warehouse("MWH.100", "AMSTERDAM-001", 10, 20)));

    assertTrue(exception.getMessage().contains("exceeds the warehouse capacity"));
  }

  @Test
  public void testCreateWithMissingRequiredFieldsShouldFail() {
    // business unit code: null or blank
    assertThrows(
        WarehouseValidationException.class,
        () -> useCase.create(warehouse(null, "AMSTERDAM-001", 10, 5)));
    assertThrows(
        WarehouseValidationException.class,
        () -> useCase.create(warehouse(" ", "AMSTERDAM-001", 10, 5)));

    // location: null or blank
    assertThrows(
        WarehouseValidationException.class, () -> useCase.create(warehouse("MWH.100", null, 10, 5)));
    assertThrows(
        WarehouseValidationException.class, () -> useCase.create(warehouse("MWH.100", " ", 10, 5)));

    // capacity: null or negative
    Warehouse missingCapacity = warehouse("MWH.100", "AMSTERDAM-001", 0, 0);
    missingCapacity.capacity = null;
    assertThrows(WarehouseValidationException.class, () -> useCase.create(missingCapacity));
    assertThrows(
        WarehouseValidationException.class,
        () -> useCase.create(warehouse("MWH.100", "AMSTERDAM-001", -1, 0)));

    // stock: null or negative
    Warehouse missingStock = warehouse("MWH.100", "AMSTERDAM-001", 10, 0);
    missingStock.stock = null;
    assertThrows(WarehouseValidationException.class, () -> useCase.create(missingStock));
    assertThrows(
        WarehouseValidationException.class,
        () -> useCase.create(warehouse("MWH.100", "AMSTERDAM-001", 10, -1)));

    assertTrue(store.rows.isEmpty());
  }
}
