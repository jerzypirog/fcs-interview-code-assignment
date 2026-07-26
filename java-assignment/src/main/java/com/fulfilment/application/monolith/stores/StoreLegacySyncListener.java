package com.fulfilment.application.monolith.stores;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.TransactionPhase;
import jakarta.inject.Inject;

/**
 * Propagates store changes to the legacy system only AFTER the database transaction has committed
 * successfully; events fired in rolled-back transactions are never delivered.
 */
@ApplicationScoped
public class StoreLegacySyncListener {

  @Inject LegacyStoreManagerGateway legacyStoreManagerGateway;

  void onStoreChanged(@Observes(during = TransactionPhase.AFTER_SUCCESS) StoreEvent event) {
    switch (event.type()) {
      case CREATED -> legacyStoreManagerGateway.createStoreOnLegacySystem(event.store());
      case UPDATED -> legacyStoreManagerGateway.updateStoreOnLegacySystem(event.store());
    }
  }
}
