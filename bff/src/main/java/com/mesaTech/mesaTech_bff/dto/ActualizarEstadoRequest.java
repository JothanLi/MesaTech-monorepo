package com.mesaTech.mesaTech_bff.dto;

// Este es el "Put" de actualizar el estado x el ID
public record ActualizarEstadoRequest(
        String estado // este string es como un; "estado: 'en_proceso'"
) {
}