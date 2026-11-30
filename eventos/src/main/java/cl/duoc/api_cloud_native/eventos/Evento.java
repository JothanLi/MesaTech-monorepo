package cl.duoc.api_cloud_native.eventos;

import java.time.Instant;
import java.util.UUID;
import jakarta.validation.constraints.*;

/** Contrato JSON común; los campos específicos se validan antes del servicio. */
public record Evento(
    @NotNull UUID eventId,
    @NotNull Instant timestamp,
    @NotBlank @Pattern(regexp="solicitud.creada|solicitud.estado|prioridad.nombre") String tipo,
    @NotNull @Positive Long entidadId,
    @Size(max=255) String prioridad,
    @Size(max=32) String estadoAnterior,
    @Size(max=32) String estadoNuevo,
    @Size(max=255) String nombreAnterior,
    @Size(max=255) String nombreNuevo
) {
    public static Evento creada(Long id, String prioridad) {
        return new Evento(UUID.randomUUID(), Instant.now(), "solicitud.creada", id, prioridad, null, null, null, null);
    }
    public static Evento estado(Long id, String anterior, String nuevo) {
        return new Evento(UUID.randomUUID(), Instant.now(), "solicitud.estado", id, null, anterior, nuevo, null, null);
    }
    public static Evento prioridad(Long id, String anterior, String nuevo) {
        return new Evento(UUID.randomUUID(), Instant.now(), "prioridad.nombre", id, null, null, null, anterior, nuevo);
    }
}
