package cl.duoc.api_cloud_native.messaging;
public record CategoriaCreadaEvent(String eventId, String tipoEvento, String fechaEvento,
                                  Long categoriaId, String nombre) { }
