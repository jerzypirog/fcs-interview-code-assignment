package com.fulfilment.application.monolith.warehouses.domain.exceptions;

/** Thrown when a warehouse operation references a warehouse that does not exist. */
public class WarehouseNotFoundException extends RuntimeException {

  public WarehouseNotFoundException(String message) {
    super(message);
  }
}
