package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.exceptions.WarehouseNotFoundException;
import com.fulfilment.application.monolith.warehouses.domain.exceptions.WarehouseValidationException;
import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class ReplaceWarehouseUseCase implements ReplaceWarehouseOperation {

  private final WarehouseStore warehouseStore;
  private final LocationResolver locationResolver;

  public ReplaceWarehouseUseCase(
      WarehouseStore warehouseStore, LocationResolver locationResolver) {
    this.warehouseStore = warehouseStore;
    this.locationResolver = locationResolver;
  }

  @Override
  public void replace(Warehouse newWarehouse) {
    WarehouseValidations.validateRequiredFields(newWarehouse);

    Warehouse previous = warehouseStore.findByBusinessUnitCode(newWarehouse.businessUnitCode);
    if (previous == null) {
      throw new WarehouseNotFoundException(
          "No active warehouse found with business unit code " + newWarehouse.businessUnitCode);
    }

    Location location = locationResolver.resolveByIdentifier(newWarehouse.location);
    if (location == null) {
      throw new WarehouseValidationException(
          "Location " + newWarehouse.location + " does not exist");
    }

    // the warehouse being replaced is excluded: it will be archived as part of this operation,
    // so it must not count against the location limits of its successor
    List<Warehouse> otherActiveAtLocation =
        warehouseStore.getAll().stream()
            .filter(existing -> newWarehouse.location.equals(existing.location))
            .filter(existing -> !existing.businessUnitCode.equals(previous.businessUnitCode))
            .toList();

    if (otherActiveAtLocation.size() >= location.maxNumberOfWarehouses) {
      throw new WarehouseValidationException(
          "Location "
              + location.identification
              + " already has the maximum number of warehouses ("
              + location.maxNumberOfWarehouses
              + ")");
    }

    int usedCapacity = otherActiveAtLocation.stream().mapToInt(existing -> existing.capacity).sum();
    if (usedCapacity + newWarehouse.capacity > location.maxCapacity) {
      throw new WarehouseValidationException(
          "Capacity "
              + newWarehouse.capacity
              + " exceeds the remaining capacity of location "
              + location.identification
              + " ("
              + (location.maxCapacity - usedCapacity)
              + ")");
    }

    if (newWarehouse.capacity < previous.stock) {
      throw new WarehouseValidationException(
          "New warehouse capacity "
              + newWarehouse.capacity
              + " cannot accommodate the stock "
              + previous.stock
              + " of the warehouse being replaced");
    }

    if (!newWarehouse.stock.equals(previous.stock)) {
      throw new WarehouseValidationException(
          "New warehouse stock "
              + newWarehouse.stock
              + " does not match the stock "
              + previous.stock
              + " of the warehouse being replaced");
    }

    LocalDateTime now = LocalDateTime.now();

    // archive first: both warehouses share the business unit code and only one may be active
    previous.archivedAt = now;
    warehouseStore.update(previous);

    newWarehouse.createdAt = now;
    newWarehouse.archivedAt = null;
    warehouseStore.create(newWarehouse);
  }
}
