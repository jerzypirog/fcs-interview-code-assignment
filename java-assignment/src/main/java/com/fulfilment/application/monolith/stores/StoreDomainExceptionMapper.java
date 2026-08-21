package com.fulfilment.application.monolith.stores;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;

@Provider
public class StoreDomainExceptionMapper implements ExceptionMapper<StoreDomainException> {

  private static final Logger LOGGER = Logger.getLogger(StoreDomainExceptionMapper.class);

  @Override
  public Response toResponse(StoreDomainException exception) {
    int code = statusFor(exception);

    if (code >= 500) {
      LOGGER.error("Failed to handle store request", exception);
    } else {
      LOGGER.debugf(
          "Store request failed with status %d: %s", code, exception.getMessage());
    }

    ApiError body = new ApiError(errorCodeFor(exception), exception.getMessage());
    return Response.status(code).entity(body).build();
  }

  private int statusFor(StoreDomainException exception) {
    if (exception instanceof StoreNotFoundException) {
      return 404;
    }
    if (exception instanceof StoreValidationException) {
      return 422;
    }
    return 400;
  }

  private String errorCodeFor(StoreDomainException exception) {
    if (exception instanceof StoreNotFoundException) {
      return "STORE_NOT_FOUND";
    }
    if (exception instanceof StoreValidationException) {
      return "STORE_VALIDATION_ERROR";
    }
    return "STORE_DOMAIN_ERROR";
  }
}
