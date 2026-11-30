package cl.duoc.api_cloud_native.eventos;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class OperacionLog {
    private static final Logger LOG = LoggerFactory.getLogger("operacion");
    private OperacionLog() {}
    public static void registrar(ConsumerRecord<String,String> r, String grupo, Object eventId, String resultado, String motivo) {
        LOG.info("grupo={} topico={} particion={} offset={} key={} eventId={} resultado={} motivo={}",
            seguro(grupo), r.topic(), r.partition(), r.offset(), seguro(r.key()), seguro(eventId), resultado, seguro(motivo));
    }
    public static String seguro(Object value) {
        if (value == null) return "desconocido";
        String s = value.toString().replaceAll("[^\\p{L}\\p{N}_.:=, /-]", "_");
        return s.substring(0, Math.min(500, s.length()));
    }
}
