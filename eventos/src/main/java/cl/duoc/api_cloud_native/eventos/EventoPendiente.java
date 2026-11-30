package cl.duoc.api_cloud_native.eventos;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="evento_outbox")
public class EventoPendiente {
    @Id @Column(length=36) public String eventId;
    @Column(nullable=false) public String topico;
    @Column(nullable=false) public String clave;
    @Column(nullable=false, length=4000) public String payload;
    @Column(nullable=false) public Instant creado;
    protected EventoPendiente() {}
    EventoPendiente(String topico, Evento e, String payload) {
        this.eventId=e.eventId().toString(); this.topico=topico; this.clave=e.entidadId().toString(); this.payload=payload; this.creado=e.timestamp();
    }
}
