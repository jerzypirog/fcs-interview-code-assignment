package com.fulfilment.application.monolith.exceptions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ErrorMapperTest {

  private final ErrorMapper errorMapper = new ErrorMapper();

  @BeforeEach
  void setUp() {
    errorMapper.objectMapper = new ObjectMapper();
  }

  @Test
  public void testWebApplicationExceptionKeepsItsStatusAndMessage() {
    Response response = errorMapper.toResponse(new WebApplicationException("not there", 404));

    assertEquals(404, response.getStatus());
    ObjectNode body = (ObjectNode) response.getEntity();
    assertEquals(404, body.get("code").asInt());
    assertEquals("not there", body.get("error").asText());
  }

  @Test
  public void testUnexpectedExceptionBecomes500() {
    Response response = errorMapper.toResponse(new IllegalStateException("boom"));

    assertEquals(500, response.getStatus());
    ObjectNode body = (ObjectNode) response.getEntity();
    assertEquals("java.lang.IllegalStateException", body.get("exceptionType").asText());
    assertTrue(body.get("error").asText().contains("boom"));
  }

  @Test
  public void testExceptionWithoutMessageOmitsErrorField() {
    Response response = errorMapper.toResponse(new RuntimeException());

    assertEquals(500, response.getStatus());
    ObjectNode body = (ObjectNode) response.getEntity();
    assertFalse(body.has("error"));
  }
}
