package cl.duoc.api_cloud_native.solicitudes.dto;

import jakarta.validation.constraints.NotBlank;

public record CambioEstadoRequest(
        @NotBlank(message = "El estado es obligatorio") String estado
) {
}
