package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fulfilment.application.monolith.warehouses.domain.exceptions.WarehouseNotFoundException;
import com.fulfilment.application.monolith.warehouses.domain.exceptions.WarehouseValidationException;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;

/**
 * Translates warehouse domain exceptions into HTTP responses, using the same JSON error shape as
 * the other endpoints.
 */
public final class WarehouseExceptionMappers {

  private static final Logger LOGGER = Logger.getLogger(WarehouseExceptionMappers.class);

  private WarehouseExceptionMappers() {}

  @Provider
  public static class ValidationExceptionMapper
      implements ExceptionMapper<WarehouseValidationException> {

    @Inject ObjectMapper objectMapper;

    @Override
    public Response toResponse(WarehouseValidationException exception) {
      LOGGER.debugf("Warehouse validation failed: %s", exception.getMessage());
      return errorResponse(objectMapper, exception, 400);
    }
  }

  @Provider
  public static class NotFoundExceptionMapper
      implements ExceptionMapper<WarehouseNotFoundException> {

    @Inject ObjectMapper objectMapper;

    @Override
    public Response toResponse(WarehouseNotFoundException exception) {
      LOGGER.debugf("Warehouse not found: %s", exception.getMessage());
      return errorResponse(objectMapper, exception, 404);
    }
  }

  private static Response errorResponse(
      ObjectMapper objectMapper, Exception exception, int code) {
    ObjectNode exceptionJson = objectMapper.createObjectNode();
    exceptionJson.put("exceptionType", exception.getClass().getName());
    exceptionJson.put("code", code);
    exceptionJson.put("error", exception.getMessage());
    return Response.status(code).entity(exceptionJson).build();
  }
}
