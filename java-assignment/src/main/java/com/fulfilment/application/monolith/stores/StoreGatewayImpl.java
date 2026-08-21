package com.fulfilment.application.monolith.stores;

import java.util.List;

import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class StoreGatewayImpl implements StoreGateway {

    @Override
    public List<Store> listAllSortedByName() {
        return Store.listAll(Sort.by("name"));
    }

    @Override
    public Store findById(Long id) {
        return Store.findById(id);
    }

    @Override
    public void persist(Store store) {
        store.persist();
    }

    @Override
    public void delete(Store store) {
        store.delete();
    }
}
