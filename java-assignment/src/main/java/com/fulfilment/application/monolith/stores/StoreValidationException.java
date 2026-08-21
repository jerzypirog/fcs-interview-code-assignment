package com.fulfilment.application.monolith.stores;

public class StoreValidationException extends StoreDomainException {

  public StoreValidationException(String message) {
    super(message);
  }
}
