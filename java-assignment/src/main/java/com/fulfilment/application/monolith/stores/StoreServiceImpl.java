package com.fulfilment.application.monolith.stores;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class StoreServiceImpl implements StoreService {

  private final StoreGateway storeGateway;
  private final StoreEventPublisher storeEventPublisher;

  @Inject
  public StoreServiceImpl(StoreGateway storeGateway, StoreEventPublisher storeEventPublisher) {
    this.storeGateway = storeGateway;
    this.storeEventPublisher = storeEventPublisher;
  }

  @Override
  public List<Store> getAll() {
    return storeGateway.listAllSortedByName();
  }

  @Override
  public Store getById(Long id) {
    return requireExistingStore(id);
  }

  @Override
  @Transactional
  public Store create(Store store) {
    if (store.id != null) {
      throw new StoreValidationException("Id was invalidly set on request.");
    }

    storeGateway.persist(store);
    storeEventPublisher.publishCreated(store);
    return store;
  }

  @Override
  @Transactional
  public Store update(Long id, Store updatedStore) {
    if (updatedStore.name == null) {
      throw new StoreValidationException("Store Name was not set on request.");
    }

    Store entity = requireExistingStore(id);
    entity.name = updatedStore.name;
    entity.quantityProductsInStock = updatedStore.quantityProductsInStock;
    storeEventPublisher.publishUpdated(entity);
    return entity;
  }

  @Override
  @Transactional
  public Store patch(Long id, Store patchStore) {
    if (patchStore.name == null) {
      throw new StoreValidationException("Store Name was not set on request.");
    }

    Store entity = requireExistingStore(id);

    entity.name = patchStore.name;
    if (patchStore.quantityProductsInStock != 0) {
      entity.quantityProductsInStock = patchStore.quantityProductsInStock;
    }

    storeEventPublisher.publishUpdated(entity);
    return entity;
  }

  @Override
  @Transactional
  public void delete(Long id) {
    Store entity = requireExistingStore(id);
    storeGateway.delete(entity);
  }

  private Store requireExistingStore(Long id) {
    Store entity = storeGateway.findById(id);
    if (entity == null) {
      throw new StoreNotFoundException("Store with id of " + id + " does not exist.");
    }
    return entity;
  }
}
