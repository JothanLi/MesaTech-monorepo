package cl.duoc.api_cloud_native.kafka;
import cl.duoc.api_cloud_native.eventos.Evento;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class PrioridadEventoService {
    private final AuditoriaRepository auditoria;
    public PrioridadEventoService(AuditoriaRepository auditoria) { this.auditoria=auditoria; }
    @Transactional
    public String procesar(Evento e) {
        if (auditoria.existsById(e.eventId().toString())) return "DUPLICADO";
        String decision=e.nombreAnterior().trim().equalsIgnoreCase(e.nombreNuevo().trim())
            ? "CORRECCION_FORMATO" : "REQUIERE_REVISION";
        auditoria.saveAndFlush(new PrioridadAuditoria(e, decision));
        return decision;
    }
}
