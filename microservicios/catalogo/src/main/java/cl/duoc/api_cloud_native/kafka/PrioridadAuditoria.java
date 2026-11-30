package cl.duoc.api_cloud_native.kafka;
import cl.duoc.api_cloud_native.eventos.*;
import jakarta.persistence.*;
@Entity @Table(name="prioridad_auditoria")
public class PrioridadAuditoria extends ResultadoEvento {
    @Column(nullable=false) public String nombreAnterior;
    @Column(nullable=false) public String nombreNuevo;
    protected PrioridadAuditoria() {}
    public PrioridadAuditoria(Evento e, String decision) {
        super(e, decision); nombreAnterior=e.nombreAnterior(); nombreNuevo=e.nombreNuevo();
    }
}
