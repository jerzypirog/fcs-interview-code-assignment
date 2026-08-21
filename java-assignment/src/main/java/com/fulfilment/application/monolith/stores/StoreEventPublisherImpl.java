package com.fulfilment.application.monolith.stores;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;

@ApplicationScoped
public class StoreEventPublisherImpl implements StoreEventPublisher {

  private final Event<StoreEvent> storeEvent;

    public StoreEventPublisherImpl(Event<StoreEvent> storeEvent) {
        this.storeEvent = storeEvent;
    }

    @Override
  public void publishCreated(Store store) {
    storeEvent.fire(new StoreEvent(store, StoreEvent.Type.CREATED));
  }

  @Override
  public void publishUpdated(Store store) {
    storeEvent.fire(new StoreEvent(store, StoreEvent.Type.UPDATED));
  }
}
