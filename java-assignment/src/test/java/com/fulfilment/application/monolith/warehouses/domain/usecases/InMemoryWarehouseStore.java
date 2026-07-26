package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import java.util.ArrayList;
import java.util.List;

/**
 * List-backed fake of the {@link WarehouseStore} port mirroring the real repository semantics:
 * lookups only see active (non-archived) warehouses, rows are kept forever.
 */
class InMemoryWarehouseStore implements WarehouseStore {

  final List<Warehouse> rows = new ArrayList<>();
  private long nextId = 1;

  @Override
  public List<Warehouse> getAll() {
    return rows.stream().filter(warehouse -> warehouse.archivedAt == null).toList();
  }

  @Override
  public void create(Warehouse warehouse) {
    warehouse.id = nextId++;
    rows.add(warehouse);
  }

  @Override
  public void update(Warehouse warehouse) {
    // rows are held by reference, so the caller's mutation is already visible here
  }

  @Override
  public void remove(Warehouse warehouse) {
    rows.removeIf(row -> row.businessUnitCode.equals(warehouse.businessUnitCode));
  }

  @Override
  public Warehouse findByBusinessUnitCode(String buCode) {
    return rows.stream()
        .filter(row -> row.businessUnitCode.equals(buCode) && row.archivedAt == null)
        .findFirst()
        .orElse(null);
  }
}
