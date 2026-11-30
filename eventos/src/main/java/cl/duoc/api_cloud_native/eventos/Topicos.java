package cl.duoc.api_cloud_native.eventos;

public final class Topicos {
    private Topicos() {}
    public static final String CREADAS = "mesatech.solicitudes.creadas";
    public static final String ESTADO = "mesatech.solicitudes.estado";
    public static final String PRIORIDAD = "mesatech.catalogo.prioridad";
    public static final String DLQ = "mesatech.eventos.dlq";
    public static final String GRUPO_CREADAS = "mesatech-solicitudes-atencion";
    public static final String GRUPO_ESTADO = "mesatech-solicitudes-historial";
    public static final String GRUPO_PRIORIDAD = "mesatech-catalogo-auditoria";
}
