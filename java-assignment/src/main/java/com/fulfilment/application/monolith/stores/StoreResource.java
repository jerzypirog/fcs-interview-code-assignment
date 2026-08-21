package com.fulfilment.application.monolith.stores;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("store")
@ApplicationScoped
@Produces("application/json")
@Consumes("application/json")
public class StoreResource {

  private final StoreService storeService;

  @Inject
  public StoreResource(StoreService storeService) {
    this.storeService = storeService;
  }

  @GET
  public List<Store> get() {
    return storeService.getAll();
  }

  @GET
  @Path("{id}")
  public Store getSingle(Long id) {
    return storeService.getById(id);
  }

  @POST
  public Response create(Store store) {
    return Response.ok(storeService.create(store)).status(201).build();
  }

  @PUT
  @Path("{id}")
  public Store update(Long id, Store updatedStore) {
    return storeService.update(id, updatedStore);
  }

  @PATCH
  @Path("{id}")
  public Store patch(Long id, Store updatedStore) {
    return storeService.patch(id, updatedStore);
  }

  @DELETE
  @Path("{id}")
  public Response delete(Long id) {
    storeService.delete(id);
    return Response.status(204).build();
  }
}
