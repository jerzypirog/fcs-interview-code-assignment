package com.fulfilment.application.monolith.stores;

import java.util.List;

public interface StoreService {

  List<Store> getAll();

  Store getById(Long id);

  Store create(Store store);

  Store update(Long id, Store updatedStore);

  Store patch(Long id, Store patchStore);

  void delete(Long id);
}
