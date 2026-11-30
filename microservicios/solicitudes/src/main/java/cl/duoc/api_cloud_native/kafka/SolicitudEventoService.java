package cl.duoc.api_cloud_native.kafka;

import cl.duoc.api_cloud_native.eventos.Evento;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SolicitudEventoService {
    private final AtencionRepository atencion;
    private final HistorialRepository historial;
    public SolicitudEventoService(AtencionRepository atencion, HistorialRepository historial) {
        this.atencion=atencion; this.historial=historial;
    }
    @Transactional
    public String creada(Evento e) {
        if (atencion.existsById(e.eventId().toString())) return "DUPLICADO";
        String decision="ALTA".equalsIgnoreCase(e.prioridad()) ? "ATENCION_PREFERENTE" : "ATENCION_NORMAL";
        atencion.saveAndFlush(new SolicitudAtencion(e, decision));
        return decision;
    }
    @Transactional
    public String estado(Evento e) {
        if (historial.existsById(e.eventId().toString())) return "DUPLICADO";
        String decision= "RESUELTA".equals(e.estadoNuevo()) || "CERRADA".equals(e.estadoNuevo())
            ? "SALIO_DE_ATENCION" : "EN_SEGUIMIENTO";
        historial.saveAndFlush(new SolicitudHistorialEstado(e, decision));
        return decision;
    }
}
