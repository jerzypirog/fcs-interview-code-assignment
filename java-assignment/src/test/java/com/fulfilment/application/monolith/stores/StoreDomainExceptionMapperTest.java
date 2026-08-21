package com.fulfilment.application.monolith.stores;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Test;

class StoreDomainExceptionMapperTest {

  private final StoreDomainExceptionMapper mapper = new StoreDomainExceptionMapper();

  @Test
  void mapsNotFoundTo404WithStableCode() {
    Response response = mapper.toResponse(new StoreNotFoundException("missing"));

    assertEquals(404, response.getStatus());
    ApiError body = assertInstanceOf(ApiError.class, response.getEntity());
    assertEquals("STORE_NOT_FOUND", body.code());
    assertEquals("missing", body.message());
  }

  @Test
  void mapsValidationTo422WithStableCode() {
    Response response = mapper.toResponse(new StoreValidationException("bad input"));

    assertEquals(422, response.getStatus());
    ApiError body = assertInstanceOf(ApiError.class, response.getEntity());
    assertEquals("STORE_VALIDATION_ERROR", body.code());
    assertEquals("bad input", body.message());
  }

  @Test
  void mapsGenericDomainErrorTo400() {
    Response response = mapper.toResponse(new StoreDomainException("boom"));

    assertEquals(400, response.getStatus());
    ApiError body = assertInstanceOf(ApiError.class, response.getEntity());
    assertEquals("STORE_DOMAIN_ERROR", body.code());
    assertEquals("boom", body.message());
  }
}
