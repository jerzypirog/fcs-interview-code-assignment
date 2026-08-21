package com.fulfilment.application.monolith.stores;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StoreServiceImplTest {

  @Mock StoreGateway storeGateway;

  @Mock StoreEventPublisher storeEventPublisher;

  @InjectMocks StoreServiceImpl service;

  @Test
  void createWithIdSetFailsValidationWithoutTouchingDependencies() {
    Store store = new Store("invalid");
    store.id = 123L;

    StoreValidationException exception =
        assertThrows(StoreValidationException.class, () -> service.create(store));

    assertEquals("Id was invalidly set on request.", exception.getMessage());
    verifyNoInteractions(storeGateway, storeEventPublisher);
  }

  @Test
  void createSuccessPersistsAndPublishesCreatedEvent() {
    Store store = new Store("created");
    doAnswer(
            invocation -> {
              Store persisted = invocation.getArgument(0);
              persisted.id = 42L;
              return null;
            })
        .when(storeGateway)
        .persist(store);

    Store result = service.create(store);

    assertSame(store, result);
    assertEquals(42L, result.id);
    verify(storeGateway).persist(store);
    verify(storeEventPublisher).publishCreated(store);
  }

  @Test
  void updateUnknownStoreThrowsNotFound() {
    when(storeGateway.findById(99L)).thenReturn(null);
    var store = new Store("x");

    StoreNotFoundException exception =
        assertThrows(StoreNotFoundException.class, () -> service.update(99L, store));

    assertEquals("Store with id of 99 does not exist.", exception.getMessage());
    verify(storeGateway).findById(99L);
    verifyNoInteractions(storeEventPublisher);
  }

  @Test
  void updateSuccessMutatesManagedEntityAndPublishesUpdatedEvent() {
    Store existing = new Store("before");
    existing.id = 7L;
    existing.quantityProductsInStock = 3;
    when(storeGateway.findById(7L)).thenReturn(existing);

    Store updated = new Store("after");
    updated.quantityProductsInStock = 11;

    Store result = service.update(7L, updated);

    assertSame(existing, result);
    assertEquals("after", existing.name);
    assertEquals(11, existing.quantityProductsInStock);
    verify(storeGateway).findById(7L);
    verify(storeEventPublisher).publishUpdated(existing);
  }

  @Test
  void patchUnknownStoreThrowsNotFound() {
    when(storeGateway.findById(13L)).thenReturn(null);

    Store x = new Store("x");
    StoreNotFoundException exception =
        assertThrows(StoreNotFoundException.class, () -> service.patch(13L, x));

    assertEquals("Store with id of 13 does not exist.", exception.getMessage());
    verify(storeGateway).findById(13L);
    verify(storeEventPublisher, never()).publishUpdated(any());
  }

  @Test
  void patchKeepsStockWhenRequestOmitsIt() {
    Store existing = new Store("before");
    existing.id = 8L;
    existing.quantityProductsInStock = 5;
    when(storeGateway.findById(8L)).thenReturn(existing);

    Store patch = new Store("after");

    Store result = service.patch(8L, patch);

    assertSame(existing, result);
    assertEquals("after", existing.name);
    assertEquals(5, existing.quantityProductsInStock);
    verify(storeEventPublisher).publishUpdated(existing);
  }

  @Test
  void patchUpdatesStockWhenRequestCarriesNonZeroValue() {
    Store existing = new Store("before");
    existing.id = 9L;
    existing.quantityProductsInStock = 5;
    when(storeGateway.findById(9L)).thenReturn(existing);

    Store patch = new Store("after");
    patch.quantityProductsInStock = 12;

    Store result = service.patch(9L, patch);

    assertSame(existing, result);
    assertEquals("after", existing.name);
    assertEquals(12, existing.quantityProductsInStock);
    verify(storeEventPublisher).publishUpdated(existing);
  }

  @Test
  void deleteUnknownStoreThrowsNotFound() {
    when(storeGateway.findById(77L)).thenReturn(null);

    assertThrows(StoreNotFoundException.class, () -> service.delete(77L));

    verify(storeGateway).findById(77L);
    verify(storeGateway, never()).delete(any());
    verifyNoInteractions(storeEventPublisher);
  }
}
