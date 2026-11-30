package cl.duoc.api_cloud_native.eventos;

import java.util.concurrent.TimeUnit;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.LoggerFactory;

@Configuration
@EnableScheduling
@ConditionalOnProperty(name="app.kafka.outbox-enabled", havingValue="true", matchIfMissing=true)
public class DespachadorOutbox {
    private final OutboxRepository repository;
    private final KafkaTemplate<String,String> kafka;
    public DespachadorOutbox(OutboxRepository repository, KafkaTemplate<String,String> kafka) {
        this.repository=repository; this.kafka=kafka;
    }
    @Scheduled(fixedDelayString="${app.kafka.outbox-interval-ms:1000}")
    @Transactional
    public void despachar() {
        for (var e : repository.findTop100ByOrderByCreadoAscEventIdAsc()) {
            try {
                var r=kafka.send(e.topico, e.clave, e.payload).get(15, TimeUnit.SECONDS).getRecordMetadata();
                LoggerFactory.getLogger("operacion").info(
                    "grupo=productor topico={} particion={} offset={} key={} eventId={} resultado=PUBLICADO motivo=outbox",
                    e.topico, r.partition(), r.offset(), e.clave, e.eventId);
                repository.delete(e);
            } catch (Exception ex) {
                if (ex instanceof InterruptedException) Thread.currentThread().interrupt();
                LoggerFactory.getLogger("operacion").warn(
                    "grupo=productor topico={} particion=-1 offset=-1 key={} eventId={} resultado=PENDIENTE motivo={}",
                    e.topico, e.clave, e.eventId, ex.getClass().getSimpleName());
                break; // Conserva orden; no adelanta eventos pendientes.
            }
        }
    }
}
