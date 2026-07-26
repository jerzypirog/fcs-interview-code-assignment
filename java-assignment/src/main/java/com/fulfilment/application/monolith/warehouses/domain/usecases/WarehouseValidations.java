package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.exceptions.WarehouseValidationException;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;

/** Field-level checks shared by the create and replace operations. */
final class WarehouseValidations {

  private WarehouseValidations() {}

  static void validateRequiredFields(Warehouse warehouse) {
    if (warehouse.businessUnitCode == null || warehouse.businessUnitCode.isBlank()) {
      throw new WarehouseValidationException("Business unit code is required");
    }
    if (warehouse.location == null || warehouse.location.isBlank()) {
      throw new WarehouseValidationException("Location is required");
    }
    if (warehouse.capacity == null || warehouse.capacity < 0) {
      throw new WarehouseValidationException("Capacity is required and must not be negative");
    }
    if (warehouse.stock == null || warehouse.stock < 0) {
      throw new WarehouseValidationException("Stock is required and must not be negative");
    }
  }
}
