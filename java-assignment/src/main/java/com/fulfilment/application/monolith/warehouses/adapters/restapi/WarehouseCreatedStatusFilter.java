package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.container.ResourceInfo;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.ext.Provider;

/**
 * Sets the 201 status declared in the OpenAPI spec for warehouse creation. The endpoint is defined
 * by the generated {@code WarehouseResource} interface, which carries no status annotation and
 * cannot be edited, so the default 200 is corrected here.
 */
@Provider
public class WarehouseCreatedStatusFilter implements ContainerResponseFilter {

  @Context ResourceInfo resourceInfo;

  @Override
  public void filter(
      ContainerRequestContext requestContext, ContainerResponseContext responseContext) {
    if (resourceInfo.getResourceMethod() != null
        && "createANewWarehouseUnit".equals(resourceInfo.getResourceMethod().getName())
        && responseContext.getStatus() == 200) {
      responseContext.setStatus(201);
    }
  }
}
