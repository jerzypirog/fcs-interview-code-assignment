package com.fulfilment.application.monolith.stores;

public interface StoreEventPublisher {

  void publishCreated(Store store);

  void publishUpdated(Store store);
}
