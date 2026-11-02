package cl.duoc.api_cloud_native.catalogo;
import cl.duoc.api_cloud_native.messaging.CategoriaCreadaEvent;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.ImmediateRequeueAmqpException;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
@Component
public class CategoriaConsumer {
    private static final Logger log = LoggerFactory.getLogger(CategoriaConsumer.class);
    private final CategoriaLocalRepository repository;
    public CategoriaConsumer(CategoriaLocalRepository repository) { this.repository=repository; }
    @RabbitListener(queues="${app.rabbitmq.queue}")
    public void recibir(CategoriaCreadaEvent evento) {
        if (evento == null || evento.categoriaId() == null || evento.categoriaId() <= 0
                || evento.nombre() == null || evento.nombre().isBlank() || evento.nombre().length()>255
                || !"categoria.creada".equals(evento.tipoEvento())) {
            throw new ImmediateRequeueAmqpException("Evento invalido: detener consumidor e inspeccionar sin retirar el mensaje");
        }
        try {
            java.util.UUID.fromString(evento.eventId());
            java.time.Instant.parse(evento.fechaEvento());
        } catch (RuntimeException ex) {
            throw new ImmediateRequeueAmqpException("Identificador o fecha del evento invalidos", ex);
        }
        // saveAndFlush termina su transaccion antes del retorno del listener y del ACK AUTO.
        repository.saveAndFlush(new CategoriaLocal(evento.categoriaId(), evento.nombre(),
                                                  evento.eventId(), evento.fechaEvento()));
        log.info("categoria_consumida categoriaId={} eventId={}", evento.categoriaId(), evento.eventId());
    }
}
