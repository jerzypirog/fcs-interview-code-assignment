package com.fulfilment.application.monolith.fulfillment;

import com.fulfilment.application.monolith.products.Product;
import com.fulfilment.application.monolith.products.ProductRepository;
import com.fulfilment.application.monolith.stores.Store;
import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;
import com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("fulfillment")
@ApplicationScoped
@Produces("application/json")
@Consumes("application/json")
public class ProductFulfillmentResource {

  // constraints from the assignment
  static final int MAX_WAREHOUSES_PER_PRODUCT_PER_STORE = 2;
  static final int MAX_WAREHOUSES_PER_STORE = 3;
  static final int MAX_PRODUCT_TYPES_PER_WAREHOUSE = 5;

  @Inject ProductRepository productRepository;
  @Inject WarehouseRepository warehouseRepository;

  public record FulfillmentRequest(Long storeId, Long productId, Long warehouseId) {}

  public record FulfillmentRepresentation(
      Long id, Long storeId, Long productId, Long warehouseId) {

    static FulfillmentRepresentation of(ProductFulfillment fulfillment) {
      return new FulfillmentRepresentation(
          fulfillment.id,
          fulfillment.store.id,
          fulfillment.product.id,
          fulfillment.warehouse.id);
    }
  }

  @GET
  public List<FulfillmentRepresentation> list() {
    return ProductFulfillment.<ProductFulfillment>listAll().stream()
        .map(FulfillmentRepresentation::of)
        .toList();
  }

  @POST
  @Transactional
  public Response create(FulfillmentRequest request) {
    if (request.storeId() == null || request.productId() == null || request.warehouseId() == null) {
      throw new WebApplicationException("storeId, productId and warehouseId are required.", 422);
    }

    Store store = Store.findById(request.storeId());
    if (store == null) {
      throw new WebApplicationException(
          "Store with id of " + request.storeId() + " does not exist.", 404);
    }

    Product product = productRepository.findById(request.productId());
    if (product == null) {
      throw new WebApplicationException(
          "Product with id of " + request.productId() + " does not exist.", 404);
    }

    DbWarehouse warehouse = warehouseRepository.findById(request.warehouseId());
    if (warehouse == null || warehouse.archivedAt != null) {
      throw new WebApplicationException(
          "No active warehouse with id of " + request.warehouseId() + " exists.", 404);
    }

    if (ProductFulfillment.count(
            "store = ?1 and product = ?2 and warehouse = ?3", store, product, warehouse)
        > 0) {
      throw new WebApplicationException("This fulfillment association already exists.", 409);
    }

    if (countDistinct(
            "select count(distinct f.warehouse.id) from ProductFulfillment f"
                + " where f.store = ?1 and f.product = ?2",
            store,
            product)
        >= MAX_WAREHOUSES_PER_PRODUCT_PER_STORE) {
      throw new WebApplicationException(
          "Product "
              + product.name
              + " is already fulfilled by the maximum of "
              + MAX_WAREHOUSES_PER_PRODUCT_PER_STORE
              + " warehouses for store "
              + store.name
              + ".",
          400);
    }

    // a warehouse that already serves this store does not add a new distinct warehouse
    boolean warehouseAlreadyServesStore =
        ProductFulfillment.count("store = ?1 and warehouse = ?2", store, warehouse) > 0;
    if (!warehouseAlreadyServesStore
        && countDistinct(
                "select count(distinct f.warehouse.id) from ProductFulfillment f"
                    + " where f.store = ?1",
                store)
            >= MAX_WAREHOUSES_PER_STORE) {
      throw new WebApplicationException(
          "Store "
              + store.name
              + " is already fulfilled by the maximum of "
              + MAX_WAREHOUSES_PER_STORE
              + " warehouses.",
          400);
    }

    // a product type the warehouse already stores does not add a new distinct product type
    boolean warehouseAlreadyStoresProduct =
        ProductFulfillment.count("warehouse = ?1 and product = ?2", warehouse, product) > 0;
    if (!warehouseAlreadyStoresProduct
        && countDistinct(
                "select count(distinct f.product.id) from ProductFulfillment f"
                    + " where f.warehouse = ?1",
                warehouse)
            >= MAX_PRODUCT_TYPES_PER_WAREHOUSE) {
      throw new WebApplicationException(
          "Warehouse "
              + warehouse.businessUnitCode
              + " already stores the maximum of "
              + MAX_PRODUCT_TYPES_PER_WAREHOUSE
              + " product types.",
          400);
    }

    ProductFulfillment fulfillment = new ProductFulfillment();
    fulfillment.store = store;
    fulfillment.product = product;
    fulfillment.warehouse = warehouse;
    fulfillment.persist();

    return Response.ok(FulfillmentRepresentation.of(fulfillment)).status(201).build();
  }

  @DELETE
  @Path("{id}")
  @Transactional
  public Response delete(Long id) {
    ProductFulfillment fulfillment = ProductFulfillment.findById(id);
    if (fulfillment == null) {
      throw new WebApplicationException(
          "Fulfillment with id of " + id + " does not exist.", 404);
    }
    fulfillment.delete();
    return Response.status(204).build();
  }

  private long countDistinct(String query, Object... params) {
    var typedQuery =
        ProductFulfillment.getEntityManager().createQuery(query, Long.class);
    for (int i = 0; i < params.length; i++) {
      typedQuery.setParameter(i + 1, params[i]);
    }
    return typedQuery.getSingleResult();
  }
}
