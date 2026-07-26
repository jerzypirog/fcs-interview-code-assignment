package com.fulfilment.application.monolith.fulfillment;

import com.fulfilment.application.monolith.products.Product;
import com.fulfilment.application.monolith.stores.Store;
import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/** Associates a Warehouse as a fulfillment unit of a Product for a Store. */
@Entity
@Table(
    name = "product_fulfillment",
    uniqueConstraints =
        @UniqueConstraint(columnNames = {"store_id", "product_id", "warehouse_id"}))
public class ProductFulfillment extends PanacheEntity {

  @ManyToOne(optional = false)
  public Store store;

  @ManyToOne(optional = false)
  public Product product;

  @ManyToOne(optional = false)
  public DbWarehouse warehouse;
}
