package com.mesaTech.mesaTech_bff.controller;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.ResourceAccessException;
import java.util.Map;
@RestControllerAdvice
public class UpstreamErrorHandler {
    @ExceptionHandler(RestClientResponseException.class)
    public ResponseEntity<String> upstream(RestClientResponseException ex) {
        MediaType type = ex.getResponseHeaders() == null ? null : ex.getResponseHeaders().getContentType();
        return ResponseEntity.status(ex.getStatusCode())
            .contentType(type == null ? MediaType.APPLICATION_JSON : type).body(ex.getResponseBodyAsString());
    }
    @ExceptionHandler(ResourceAccessException.class)
    public ResponseEntity<?> unavailable(ResourceAccessException ex) {
        return ResponseEntity.status(503).body(Map.of("codigo", "SERVICIO_NO_DISPONIBLE",
            "mensaje", "No se pudo confirmar el resultado del servicio. Verifique antes de reintentar."));
    }
}
