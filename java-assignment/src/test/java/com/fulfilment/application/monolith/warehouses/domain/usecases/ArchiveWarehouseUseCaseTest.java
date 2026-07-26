package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fulfilment.application.monolith.warehouses.domain.exceptions.WarehouseNotFoundException;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

public class ArchiveWarehouseUseCaseTest {

  private final InMemoryWarehouseStore store = new InMemoryWarehouseStore();
  private final ArchiveWarehouseUseCase useCase = new ArchiveWarehouseUseCase(store);

  @Test
  public void testArchiveShouldSetArchivedAtAndKeepTheRow() {
    Warehouse warehouse = new Warehouse();
    warehouse.businessUnitCode = "MWH.100";
    warehouse.location = "ZWOLLE-001";
    warehouse.capacity = 30;
    warehouse.stock = 10;
    store.create(warehouse);

    useCase.archive(warehouse);

    assertNotNull(warehouse.archivedAt);
    // archived warehouses disappear from the active view but stay stored as history
    assertTrue(store.getAll().isEmpty());
    assertEquals(1, store.rows.size());
  }

  @Test
  public void testArchiveNullWarehouseShouldFail() {
    assertThrows(WarehouseNotFoundException.class, () -> useCase.archive(null));
  }

  @Test
  public void testArchiveAlreadyArchivedWarehouseShouldFail() {
    Warehouse warehouse = new Warehouse();
    warehouse.businessUnitCode = "MWH.100";
    warehouse.archivedAt = LocalDateTime.now().minusDays(1);

    assertThrows(WarehouseNotFoundException.class, () -> useCase.archive(warehouse));
  }
}
