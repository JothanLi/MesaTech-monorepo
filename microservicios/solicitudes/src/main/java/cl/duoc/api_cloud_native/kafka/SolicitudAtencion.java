package cl.duoc.api_cloud_native.kafka;
import cl.duoc.api_cloud_native.eventos.*;
import jakarta.persistence.*;
@Entity @Table(name="solicitud_atencion")
public class SolicitudAtencion extends ResultadoEvento {
    @Column(nullable=false) public String prioridad;
    protected SolicitudAtencion() {}
    public SolicitudAtencion(Evento e, String decision) { super(e, decision); prioridad=e.prioridad(); }
}
