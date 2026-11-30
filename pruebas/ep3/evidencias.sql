-- Ejecutar las dos primeras consultas SOLO en RDS Solicitudes.
SELECT event_id, entidad_id AS solicitud_id, timestamp, prioridad, decision
FROM solicitud_atencion ORDER BY timestamp DESC;
SELECT event_id, entidad_id AS solicitud_id, timestamp, estado_anterior, estado_nuevo, decision
FROM solicitud_historial_estado ORDER BY timestamp DESC;
-- Ejecutar esta consulta SOLO en RDS Catálogo.
SELECT event_id, entidad_id AS prioridad_id, timestamp, nombre_anterior, nombre_nuevo, decision
FROM prioridad_auditoria ORDER BY timestamp DESC;
-- En cada RDS: deben drenarse cuando Kafka esté disponible.
SELECT event_id, topico, clave, creado FROM evento_outbox ORDER BY creado;
