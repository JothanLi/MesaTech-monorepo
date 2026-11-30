package cl.duoc.api_cloud_native.eventos;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import tools.jackson.databind.json.JsonMapper;

/** Se inserta en la misma transacción que el cambio de dominio. */
@Service
public class PublicadorEventos {
    private final OutboxRepository repository;
    private final JsonMapper json=JsonMapper.builder().build();
    public PublicadorEventos(OutboxRepository repository) { this.repository=repository; }
    @Transactional(propagation=Propagation.MANDATORY)
    public void registrar(String topico, Evento evento) {
        repository.save(new EventoPendiente(topico, evento, json.writeValueAsString(evento)));
    }
}
