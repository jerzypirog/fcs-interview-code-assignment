package com.fulfilment.application.monolith.warehouses.adapters.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fulfilment.application.monolith.warehouses.domain.exceptions.WarehouseNotFoundException;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/** Direct repository tests; @TestTransaction rolls every test back, leaving no data behind. */
@QuarkusTest
public class WarehouseRepositoryTest {

  @Inject WarehouseRepository warehouseRepository;

  private static Warehouse warehouse(String buCode) {
    Warehouse warehouse = new Warehouse();
    warehouse.businessUnitCode = buCode;
    warehouse.location = "AMSTERDAM-001";
    warehouse.capacity = 10;
    warehouse.stock = 5;
    warehouse.createdAt = LocalDateTime.now();
    return warehouse;
  }

  @Test
  @TestTransaction
  public void testCreateAssignsIdAndFindIgnoresArchivedRows() {
    Warehouse created = warehouse("TSTR.001");
    warehouseRepository.create(created);
    assertNotNull(created.id);

    assertEquals(10, warehouseRepository.findByBusinessUnitCode("TSTR.001").capacity);

    // archive it through update; the active-only lookup must stop returning it
    created.archivedAt = LocalDateTime.now();
    warehouseRepository.update(created);
    assertNull(warehouseRepository.findByBusinessUnitCode("TSTR.001"));
  }

  @Test
  @TestTransaction
  public void testUpdateUnknownBusinessUnitCodeThrowsNotFound() {
    assertThrows(
        WarehouseNotFoundException.class, () -> warehouseRepository.update(warehouse("TSTR.404")));
  }

  @Test
  @TestTransaction
  public void testRemoveDeletesTheRow() {
    Warehouse created = warehouse("TSTR.002");
    warehouseRepository.create(created);

    warehouseRepository.remove(created);

    assertNull(warehouseRepository.findByBusinessUnitCode("TSTR.002"));
    assertEquals(0, warehouseRepository.count("businessUnitCode", "TSTR.002"));
  }
}
