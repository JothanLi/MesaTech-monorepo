package cl.duoc.api_cloud_native;
import cl.duoc.api_cloud_native.eventos.*;
import cl.duoc.api_cloud_native.kafka.*;
import cl.duoc.api_cloud_native.entity.Prioridad;
import cl.duoc.api_cloud_native.service.CatalogoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
class PrioridadKafkaTest {
    @Autowired PrioridadEventoService service;
    @Autowired AuditoriaRepository auditoria;
    @Autowired CatalogoService catalogo;
    @Autowired OutboxRepository outbox;
    @Test void ambasRamasYReentrega() {
        var formato=Evento.prioridad(1L," Alta ","ALTA");
        assertEquals("CORRECCION_FORMATO",service.procesar(formato));
        assertEquals("DUPLICADO",service.procesar(formato));
        assertEquals("CORRECCION_FORMATO",auditoria.findById(formato.eventId().toString()).orElseThrow().decision);
        assertEquals("REQUIERE_REVISION",service.procesar(Evento.prioridad(1L,"BAJA","ALTA")));
    }
    @Test void renombrarPorRutaExistenteGeneraOutbox() {
        var prioridad=catalogo.crearPrioridad(new Prioridad("BAJA-TEST","prueba"));
        long antes=outbox.count();
        catalogo.actualizarPrioridad(prioridad.getId(),new Prioridad("ALTA-TEST","prueba"));
        assertEquals(antes+1,outbox.count());
    }
}
