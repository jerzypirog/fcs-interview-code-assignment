package com.fulfilment.application.monolith.stores;

public class StoreDomainException extends RuntimeException {

  public StoreDomainException(String message) {
    super(message);
  }

  public StoreDomainException(String message, Throwable cause) {
    super(message, cause);
  }
}
