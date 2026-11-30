package cl.duoc.api_cloud_native.eventos;

import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.*;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.*;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
@EnableKafka
public class KafkaConfig {
    @Bean
    DeadLetterPublishingRecoverer deadLetterRecoverer(KafkaTemplate<String,String> template) {
        var recoverer = new DeadLetterPublishingRecoverer(template,
            (record, error) -> new TopicPartition(Topicos.DLQ, record.partition()));
        recoverer.setFailIfSendResultIsError(true);
        return recoverer;
    }
    @Bean
    DefaultErrorHandler kafkaErrorHandler(DeadLetterPublishingRecoverer recoverer) {
        var handler = new DefaultErrorHandler((record, error) -> {
            recoverer.accept(record, error);
            // No mensajes de excepción: pueden contener SQL o valores sensibles.
            org.slf4j.LoggerFactory.getLogger("operacion").warn(
                "grupo=error-handler topico={} particion={} offset={} key={} eventId=desconocido resultado=DLQ motivo={}",
                record.topic(), record.partition(), record.offset(), OperacionLog.seguro(record.key()), error.getClass().getSimpleName());
        }, new FixedBackOff(1000L, 3L));
        handler.setCommitRecovered(true);
        return handler;
    }
}
