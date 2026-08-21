package com.fulfilment.application.monolith.stores;

import java.util.List;

public interface StoreGateway {

  List<Store> listAllSortedByName();

  Store findById(Long id);

  void persist(Store store);

  void delete(Store store);
}
