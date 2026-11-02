package cl.duoc.api_cloud_native.controller;
import cl.duoc.api_cloud_native.messaging.PublicacionFallidaException;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
@RestControllerAdvice
public class PublicacionErrorHandler {
    @ExceptionHandler(PublicacionFallidaException.class)
    public ResponseEntity<?> publicacionFallida(PublicacionFallidaException ex) {
        return ResponseEntity.status(503).body(Map.of("codigo", "PUBLICACION_NO_CONFIRMADA",
            "mensaje", ex.getMessage(), "categoriaGuardada", true,
            "categoriaId", ex.getEvento().categoriaId(), "eventId", ex.getEvento().eventId()));
    }
}
