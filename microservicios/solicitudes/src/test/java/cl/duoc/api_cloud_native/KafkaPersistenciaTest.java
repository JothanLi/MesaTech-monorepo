package cl.duoc.api_cloud_native;

import cl.duoc.api_cloud_native.eventos.*;
import cl.duoc.api_cloud_native.kafka.*;
import cl.duoc.api_cloud_native.catalogo.*;
import cl.duoc.api_cloud_native.solicitudes.model.*;
import cl.duoc.api_cloud_native.solicitudes.service.SolicitudService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class KafkaPersistenciaTest {
    @Autowired SolicitudEventoService service;
    @Autowired AtencionRepository atencion;
    @Autowired HistorialRepository historial;
    @Autowired OutboxRepository outbox;
    @Autowired SolicitudService solicitudes;
    @Autowired CategoriaLocalRepository categorias;
    @Autowired PlatformTransactionManager transactions;
    @Test void ambasRamasYPersistenciaIdempotente() {
        Evento alta=Evento.creada(81L,"aLtA");
        assertEquals("ATENCION_PREFERENTE",service.creada(alta));
        assertEquals("DUPLICADO",service.creada(alta));
        assertEquals("ATENCION_PREFERENTE",atencion.findById(alta.eventId().toString()).orElseThrow().decision);
        assertEquals("ATENCION_NORMAL",service.creada(Evento.creada(81L,"BAJA")));
        for (String estado : new String[]{"RESUELTA","CERRADA"})
            assertEquals("SALIO_DE_ATENCION",service.estado(Evento.estado(81L,"EN_PROCESO",estado)));
        assertEquals("EN_SEGUIMIENTO",service.estado(Evento.estado(81L,"ABIERTA","EN_PROCESO")));
    }
    @Test void operacionYOutboxSeConfirmanYReviertenJuntas() {
        categorias.saveAndFlush(new CategoriaLocal(990L,"Kafka prueba","evento","fecha"));
        var s=new Solicitud(); s.setCategoriaId(990L); s.setPrioridad("ALTA"); s.setTitulo("Kafka"); s.setDescripcion("Prueba");
        long antes=outbox.count();
        var creada=solicitudes.crearSolicitud(s,"usuario-test");
        assertNotNull(creada.getId()); assertEquals(antes+1,outbox.count());
        var tx=new TransactionTemplate(transactions);
        tx.executeWithoutResult(status -> {
            var rollback=new Solicitud(); rollback.setCategoriaId(990L); rollback.setPrioridad("BAJA");
            rollback.setTitulo("Rollback"); rollback.setDescripcion("Prueba");
            solicitudes.crearSolicitud(rollback,"usuario-test"); status.setRollbackOnly();
        });
        assertEquals(antes+1,outbox.count());
        solicitudes.cambiarEstado(creada.getId(),EstadoSolicitud.ASIGNADA);
        assertEquals(antes+2,outbox.count());
    }
}
