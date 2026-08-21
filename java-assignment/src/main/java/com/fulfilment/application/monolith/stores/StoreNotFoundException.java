package com.fulfilment.application.monolith.stores;

public class StoreNotFoundException extends StoreDomainException {

  public StoreNotFoundException(String message) {
    super(message);
  }
}
