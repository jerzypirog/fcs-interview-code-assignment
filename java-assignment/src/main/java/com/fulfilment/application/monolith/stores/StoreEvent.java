package com.fulfilment.application.monolith.stores;

/** CDI event fired inside a transaction whenever a {@link Store} is created or updated. */
public record StoreEvent(Store store, Type type) {

  public enum Type {
    CREATED,
    UPDATED
  }
}
