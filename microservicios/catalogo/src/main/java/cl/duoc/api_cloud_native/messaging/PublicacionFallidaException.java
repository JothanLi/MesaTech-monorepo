package cl.duoc.api_cloud_native.messaging;
public class PublicacionFallidaException extends RuntimeException {
    private final CategoriaCreadaEvent evento;
    public PublicacionFallidaException(CategoriaCreadaEvent evento, Throwable cause) {
        super("La categoria quedo guardada, pero no se pudo confirmar su publicacion. Verifique antes de reintentar.", cause);
        this.evento = evento;
    }
    public CategoriaCreadaEvent getEvento() { return evento; }
}
