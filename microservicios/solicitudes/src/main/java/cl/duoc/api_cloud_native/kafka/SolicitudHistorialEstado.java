package cl.duoc.api_cloud_native.kafka;
import cl.duoc.api_cloud_native.eventos.*;
import jakarta.persistence.*;
@Entity @Table(name="solicitud_historial_estado")
public class SolicitudHistorialEstado extends ResultadoEvento {
    @Column(nullable=false) public String estadoAnterior;
    @Column(nullable=false) public String estadoNuevo;
    protected SolicitudHistorialEstado() {}
    public SolicitudHistorialEstado(Evento e, String decision) {
        super(e, decision); estadoAnterior=e.estadoAnterior(); estadoNuevo=e.estadoNuevo();
    }
}
