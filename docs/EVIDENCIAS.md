# Informe y guion de evidencias EP2

Estado inicial: PENDIENTE de ejecución en AWS. No sustituir «pendiente» por «aprobado» sin
ejecutar la prueba y adjuntar evidencia verificable sin secretos.

## Inventario real

| Recurso | Nombre | ID | IP privada / endpoint | Proceso / base |
|---|---|---|---|---|
| EC2 A | pendiente | pendiente | pendiente | Catálogo + BFF |
| EC2 B | pendiente | pendiente | pendiente | Solicitudes |
| EC2 C | pendiente | pendiente | pendiente | RabbitMQ |
| RDS Catálogo | pendiente | pendiente | pendiente | mesatech_catalogo |
| RDS Solicitudes | pendiente | pendiente | pendiente | mesatech_solicitudes |

Registrar commit entregado, integrantes, fecha, Java, Spring Boot, Docker, Compose, versión
y digest de RabbitMQ. Capturar creación de RDS y EC2, conexiones propias sin passwords,
reglas SG, firewall SO, puertos publicados, vhost, usuarios, permisos, exchange, cola y binding.
Adjuntar el registro de instalación desde EC2 C sin broker, no solo el resultado final.

## Pruebas

Para cada fila registrar fecha, preparación, usuario/rol, datos, resultado obtenido y archivo
de evidencia. Usar nombres únicos como `EP2-P3-20261102-01`; conservar categoriaId y eventId.

| Prueba | Ejecución y esperado | Obtenido | Evidencias |
|---|---|---|---|
| P1 | EC2 A != B != C y endpoints/IDs RDS distintos; cada proceso usa su RDS | Pendiente | Pendiente |
| P2 | Crear desde React admin; fila Catálogo, log publicación, consumo, fila local; solicitud usando ese ID | Pendiente | Pendiente |
| P3 | Detener consumidor; crear categoría; fila en Catálogo, mensaje Ready y ausencia en copia local | Pendiente | Pendiente |
| P4 | Iniciar consumidor P3; fila local con mismo ID/eventId; Ready y Unacked del caso en cero | Pendiente | Pendiente |
| P5 | Detener consumidor, publicar nueva categoría, verificar Ready, recrear broker conservando volumen/hostname; confirmar topología y pendiente; consumir y consultar RDS | Pendiente | Pendiente |
| P6 | Reiniciar ambos microservicios; consultar de nuevo registros en los dos RDS | Pendiente | Pendiente |
| P7 | Parar broker, crear categoría: HTTP 503 con categoriaId/eventId; comprobar fila real en RDS Catálogo; restablecer broker y explicar inconsistencia | Pendiente | Pendiente |
| P8 | Login, acceso autorizado, 401 sin token, 403 rol insuficiente, rechazo resolver desde ASIGNADA, v1 y v2 | Pendiente | Pendiente |

P3 puede detener solo el listener con RABBITMQ_CONSUMER_ENABLED=false y reinicio del servicio.
P4 vuelve a true y reinicia. Guardar configuración y logs para demostrarlo.

```bash
# P5, desde infra/rabbitmq en C; después de verificar mensaje Ready:
sudo docker compose up -d --force-recreate rabbitmq
sudo docker compose exec rabbitmq rabbitmq-diagnostics -q ping
sudo docker compose exec rabbitmq rabbitmqctl list_queues -p mesatech name messages_ready messages_unacknowledged
# P7:
sudo docker compose stop rabbitmq
# Ejecutar POST desde interfaz y guardar respuesta; luego:
sudo docker compose start rabbitmq
```

Esperar healthcheck después de recrear, antes de consultar. No usar down -v. No retirar
mensajes usando Get messages; si se inspeccionan, usar requeue=true y documentarlo.

Consultas en CADA EC2 propietaria con `mysql -h ENDPOINT_PROPIO -u USUARIO_PROPIO -p BASE`:

```sql
-- EC2 A / RDS Catálogo, reemplazar 10 por ID real:
SELECT id, nombre, descripcion FROM categorias WHERE id=10;
-- EC2 B / RDS Solicitudes:
SELECT categoria_id, nombre, event_id, fecha_evento FROM categorias_locales WHERE categoria_id=10;
SELECT id, categoria_id, categoria, estado FROM solicitudes WHERE categoria_id=10;
```

No presentar cola vacía como única prueba: siempre mostrar fila persistida y correlación.
No mostrar tokens, passwords, archivos env reales ni claves privadas en capturas.

## Guion de presentación

1. Problema EP1 y cambio EP2: réplica asíncrona de categorías.
2. Diagrama real y evidencia P1: tres EC2 y dos RDS independientes.
3. Instalación nueva: Compose, versiones, volumen, hostname y puertos.
4. Red y permisos: SG, usuarios diferenciados y vhost.
5. Contrato y trazabilidad P2: HTTP -> categoriaId/eventId -> consumidor -> RDS.
6. P3-P5: espera, recuperación del consumidor y recreación del broker.
7. P6-P8: persistencia, fallo controlado y continuidad de seguridad/estados/versiones.
8. Límites: dos operaciones separadas, posibles reentregas, sin exactamente-una-vez.

## Defensa individual

- ¿Qué prueba la confirmación del publicador y qué NO prueba?
- ¿Por qué dos esquemas en una RDS no cumplen?
- ¿Qué diferencia hay entre puertos Docker y reglas SG?
- ¿Por qué una cola durable no basta sin mensaje persistente y volumen conservado?
- ¿Qué queda guardado cuando RabbitMQ falla y cómo se identifica?
- ¿Cuándo confirma el consumidor y qué sucede si RDS rechaza el guardado?
- ¿Cómo sabe React que puede usar la categoría?

La versión final del informe y diapositivas debe incorporar capturas reales y resultados,
no solo este guion. C1-C8 son grupales (90 puntos); C9 es defensa individual (10).
