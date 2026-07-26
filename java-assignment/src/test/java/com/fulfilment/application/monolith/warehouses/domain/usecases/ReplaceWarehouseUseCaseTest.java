package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fulfilment.application.monolith.location.LocationGateway;
import com.fulfilment.application.monolith.warehouses.domain.exceptions.WarehouseNotFoundException;
import com.fulfilment.application.monolith.warehouses.domain.exceptions.WarehouseValidationException;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

public class ReplaceWarehouseUseCaseTest {

  private final InMemoryWarehouseStore store = new InMemoryWarehouseStore();
  private final ReplaceWarehouseUseCase useCase =
      new ReplaceWarehouseUseCase(store, new LocationGateway());

  private static Warehouse warehouse(String buCode, String location, int capacity, int stock) {
    Warehouse warehouse = new Warehouse();
    warehouse.businessUnitCode = buCode;
    warehouse.location = location;
    warehouse.capacity = capacity;
    warehouse.stock = stock;
    return warehouse;
  }

  private Warehouse existing(String buCode, String location, int capacity, int stock) {
    Warehouse warehouse = warehouse(buCode, location, capacity, stock);
    warehouse.createdAt = LocalDateTime.now().minusYears(1);
    store.create(warehouse);
    return warehouse;
  }

  @Test
  public void testReplaceShouldArchiveOldAndCreateNewWithSameBusinessUnitCode() {
    // ZWOLLE-001 allows only 1 warehouse: replacing in place must still work
    Warehouse old = existing("MWH.100", "ZWOLLE-001", 30, 10);

    Warehouse replacement = warehouse("MWH.100", "ZWOLLE-001", 35, 10);
    useCase.replace(replacement);

    assertNotNull(old.archivedAt);
    assertNull(replacement.archivedAt);
    assertNotNull(replacement.createdAt);
    assertEquals(2, store.rows.size());
    assertEquals(1, store.getAll().size());
    assertEquals(35, store.findByBusinessUnitCode("MWH.100").capacity);
  }

  @Test
  public void testReplaceUnknownBusinessUnitCodeShouldFail() {
    assertThrows(
        WarehouseNotFoundException.class,
        () -> useCase.replace(warehouse("MWH.404", "ZWOLLE-001", 30, 10)));
  }

  @Test
  public void testReplaceWithUnknownLocationShouldFail() {
    existing("MWH.100", "ZWOLLE-001", 30, 10);

    assertThrows(
        WarehouseValidationException.class,
        () -> useCase.replace(warehouse("MWH.100", "UNKNOWN-999", 30, 10)));
  }

  @Test
  public void testReplaceWithCapacityBelowPreviousStockShouldFail() {
    existing("MWH.100", "ZWOLLE-001", 30, 20);

    WarehouseValidationException exception =
        assertThrows(
            WarehouseValidationException.class,
            () -> useCase.replace(warehouse("MWH.100", "ZWOLLE-001", 15, 20)));

    assertTrue(exception.getMessage().contains("cannot accommodate"));
  }

  @Test
  public void testReplaceWithStockMismatchShouldFail() {
    existing("MWH.100", "ZWOLLE-001", 30, 10);

    WarehouseValidationException exception =
        assertThrows(
            WarehouseValidationException.class,
            () -> useCase.replace(warehouse("MWH.100", "ZWOLLE-001", 30, 25)));

    assertTrue(exception.getMessage().contains("does not match"));
  }

  @Test
  public void testReplaceCountsOtherWarehousesAgainstLocationCapacity() {
    // AMSTERDAM-001 maxCapacity is 100; the other warehouse uses 50 of it
    existing("MWH.100", "AMSTERDAM-001", 50, 10);
    existing("MWH.101", "AMSTERDAM-001", 40, 10);

    WarehouseValidationException exception =
        assertThrows(
            WarehouseValidationException.class,
            () -> useCase.replace(warehouse("MWH.101", "AMSTERDAM-001", 60, 10)));

    assertTrue(exception.getMessage().contains("exceeds the remaining capacity"));

    // within the remaining capacity (100 - 50 = 50) the replacement succeeds
    useCase.replace(warehouse("MWH.101", "AMSTERDAM-001", 50, 10));
    assertEquals(50, store.findByBusinessUnitCode("MWH.101").capacity);
  }
}
