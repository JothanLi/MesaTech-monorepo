package cl.duoc.api_cloud_native.eventos;

import java.time.Instant;
import jakarta.persistence.*;

@MappedSuperclass
public abstract class ResultadoEvento {
    @Id @Column(length=36) public String eventId;
    @Column(nullable=false) public Instant timestamp;
    @Column(nullable=false) public Long entidadId;
    @Column(nullable=false, length=40) public String decision;
    protected ResultadoEvento() {}
    protected ResultadoEvento(Evento e, String decision) {
        this.eventId=e.eventId().toString(); this.timestamp=e.timestamp(); this.entidadId=e.entidadId(); this.decision=decision;
    }
}
