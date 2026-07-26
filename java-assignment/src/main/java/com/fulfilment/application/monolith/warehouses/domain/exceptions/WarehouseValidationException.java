package com.fulfilment.application.monolith.warehouses.domain.exceptions;

/** Thrown when a warehouse operation violates a business rule. */
public class WarehouseValidationException extends RuntimeException {

  public WarehouseValidationException(String message) {
    super(message);
  }
}
