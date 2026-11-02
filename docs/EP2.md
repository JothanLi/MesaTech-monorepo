# Adaptación EP2 de MesaTech

## Estado de esta entrega

Backend y archivos de despliegue preparados. No se han creado ni verificado recursos AWS.
React no estaba en las carpetas proporcionadas: su integración y P2/P8 desde la interfaz
siguen pendientes. Este documento no reemplaza las evidencias reales ni acredita una nota.

## Cambios respecto de EP1

- Catálogo guarda una categoría nueva y publica `categoria.creada`. Espera confirmación
  del broker y comprueba retornos por ausencia de ruta; no espera al consumidor.
- Solicitudes consume JSON y guarda `categorias_locales` en su propio RDS antes del ACK.
- `GET /v1/solicitudes/categorias` expone exclusivamente la copia local a través del BFF.
- Crear solicitud acepta `categoriaId` y utiliza el nombre guardado localmente. Por
  compatibilidad también acepta el campo anterior `categoria`, buscando por nombre local.
- Una categoría no recibida produce HTTP 409. El BFF conserva los errores del microservicio.
- Fallo de publicación produce HTTP 503 con `categoriaGuardada`, `categoriaId` y `eventId`.
- Se conservan las rutas v1/v2, JWT, roles del BFF y las transiciones de solicitudes.
- La inicialización automática de categorías de `data.sql` queda desactivada: insertar por
  SQL no genera eventos. Las pruebas deben crear categorías nuevas por la API.

## Arquitectura que debe desplegarse

```mermaid
flowchart LR
  R[React + MSAL] --> E[Microsoft Entra ID]
  R --> G[AWS API Gateway]
  subgraph A[EC2 A]
    B[BFF: JWT y roles]
    C[Catálogo: publicador]
  end
  subgraph BB[EC2 B]
    S[Solicitudes: consumidor]
  end
  subgraph CC[EC2 C: Ubuntu 24.04]
    Q[RabbitMQ en Docker Compose]
  end
  G --> B
  B --> C
  B --> S
  C --> DC[(RDS exclusivo Catálogo)]
  C -->|categoria.creada| Q
  Q -->|solicitudes.catalogo.queue| S
  S --> DS[(RDS exclusivo Solicitudes)]
```

Es un diseño propuesto: completar el inventario con IDs reales antes de presentarlo como
diagrama de despliegue. BFF puede compartir A o B. No se conectan bases entre sí.

## Contrato

| Campo | Tipo JSON | Significado |
|---|---|---|
| eventId | string UUID | Identificador del evento, también AMQP messageId |
| tipoEvento | string | `categoria.creada` |
| fechaEvento | string | ISO 8601 UTC, producido por `Instant.now()` |
| categoriaId | number entero positivo | ID del registro en RDS Catálogo |
| nombre | string, 1 a 255 caracteres | Nombre de la categoría |

Ejemplo ilustrativo, reemplazar por el mensaje real de P2 en el informe:

```json
{"eventId":"f96b2c55-c0d2-4b3d-9782-09d225596e42","tipoEvento":"categoria.creada","fechaEvento":"2026-11-02T12:00:00Z","categoriaId":10,"nombre":"Redes EP2"}
```

Exchange `catalogo.exchange`: direct y durable. Routing key `categoria.creada`.
Cola `solicitudes.catalogo.queue`: durable, classic, sin autoeliminación.
Virtual host `mesatech`. El administrador crea la topología; las aplicaciones no la declaran.
`catalogo_pub` solo escribe el exchange; `solicitudes_cons` solo lee la cola. Ambos sin tags
administrativos ni permiso configure. Declaraciones pasivas del listener comprueban la cola.

## Instalación desde cero en EC2 C

1. Crear EC2 con Ubuntu 24.04 LTS. Capturar ID, IP privada y estado inicial sin broker.
2. Copiar `infra/rabbitmq` y ejecutar `bash instalar-docker-ubuntu.sh`. Registrar salida
   de `docker version`, `docker compose version` y `/etc/os-release`.
3. En esa carpeta, copiar `.env.example` a `.env`, completar credenciales distintas de las
   aplicaciones y ejecutar `chmod 600 .env`. Los valores reales no se suben a Git.
4. Ejecutar:

```bash
sudo docker compose config --quiet
sudo docker compose pull
sudo docker compose up -d
sudo docker compose ps
sudo docker compose logs --tail=100 rabbitmq
sudo docker compose exec rabbitmq rabbitmq-diagnostics -q ping
python3 configurar.py
sudo docker compose exec rabbitmq rabbitmqctl list_permissions -p mesatech
sudo docker compose exec rabbitmq rabbitmqctl list_exchanges -p mesatech name type durable
sudo docker compose exec rabbitmq rabbitmqctl list_bindings -p mesatech
sudo docker compose exec rabbitmq rabbitmqctl list_queues -p mesatech name durable messages_ready messages_unacknowledged
```

`config --quiet` valida sin imprimir los secretos expandidos; `pull` descarga la imagen;
`up` inicia el servicio; `ps`, logs y diagnóstico verifican el broker. `configurar.py`
solicita passwords sin mostrarlos y usa la API de administración por loopback en EC2 C.
Volver a ejecutarlo actualiza passwords: coordinar los nuevos valores con las aplicaciones.

La imagen está fijada a `rabbitmq:4.1.4-management`. El hostname estable y el volumen
`mesatech_rabbitmq_data` conservan el estado al recrear el contenedor. La etiqueta no implica
haber validado su descarga en AWS: registrar versión y digest reales durante la instalación.
No ejecutar `down -v` ni eliminar el volumen en P5. Cambiar credenciales DEFAULT en `.env`
no cambia usuarios ya existentes en un volumen inicializado.

## RDS y arranque Java

Crear DOS instancias RDS MySQL privadas, con endpoints e identificadores diferentes.
En cada instancia, mediante su administrador y desde la EC2 propietaria, crear su base y
usuario de aplicación con password nuevo. Ejemplo conceptual para Catálogo:

```sql
CREATE DATABASE mesatech_catalogo CHARACTER SET utf8mb4;
CREATE USER 'mesatech_catalogo'@'%' IDENTIFIED BY '<PASSWORD_REAL_NO_VERSIONAR>';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES
ON mesatech_catalogo.* TO 'mesatech_catalogo'@'%';
```

Repetir en la OTRA instancia usando `mesatech_solicitudes`. El SG limita el origen de red.
No usar root/admin para la aplicación. Hibernate `ddl-auto=update` crea/actualiza tablas sin
borrarlas al reiniciar; requiere esos permisos DDL. Hacer respaldo antes de adaptar datos EP1.
Tablas Catálogo: `categorias`, `prioridades`. Solicitudes: `solicitudes`, `categorias_locales`.
`categorias_locales.categoria_id` es el ID original, no autogenerado; las solicitudes antiguas
pueden tener `categoria_id` nulo. Las nuevas siempre se validan contra la copia local.

Compilar con JDK 17 o superior (POM target 17, Spring Boot 4.1.1 y Maven wrapper 3.9.16):

```powershell
.\mvnw.cmd test
.\mvnw.cmd package
```

En Linux: `chmod +x mvnw; ./mvnw package`. Para cada EC2 instalar Java, copiar el JAR de su
módulo a `/opt/mesatech/catalogo/app.jar` o `/opt/mesatech/solicitudes/app.jar`; el BFF a
`/opt/mesatech/bff/app.jar` en A. Crear esas carpetas y hacerlas accesibles al usuario ubuntu.
Copiar `infra/mesatech@.service` a `/etc/systemd/system/`. Crear `/etc/mesatech` y los archivos
`catalogo.env`, `solicitudes.env`, `bff.env` usando los `.env.example` respectivos, con modo
600 y propietario root. Systemd lee EnvironmentFile: Java NO carga `.env` automáticamente.

```bash
sudo systemctl daemon-reload
# En A:
sudo systemctl enable --now mesatech@catalogo mesatech@bff
# En B:
sudo systemctl enable --now mesatech@solicitudes
sudo journalctl -u mesatech@solicitudes -n 100 --no-pager
```

Completar DB_URL, DB_USER, DB_PASSWORD, ENTRA_ISSUER, ENTRA_AUDIENCE, RABBITMQ_HOST
(IP privada C), RABBITMQ_USER y RABBITMQ_PASSWORD por servicio. BFF solo lleva URLs de
servicios y Entra, sin DB ni RabbitMQ. Las prioridades se crean por las rutas administrativas
EP1. No habilitar SQL_INIT_MODE=always para intentar replicar categorías.

Orden: RDS y reglas de red -> broker -> configurar topología/usuarios -> Catálogo ->
Solicitudes -> BFF -> API Gateway -> React. Recuperación: RDS -> broker -> microservicios ->
BFF. Detener/reiniciar con `systemctl stop/restart mesatech@NOMBRE`; broker con Compose.

## Red mínima

| Destino | Puerto | Origen autorizado |
|---|---|---|
| EC2 C | 5672 | SG de EC2 A y SG de EC2 B |
| EC2 C | 15672 | IP administrativa /32 |
| RDS Catálogo | 3306 | SG de EC2 A |
| RDS Solicitudes | 3306 | SG de EC2 B |
| EC2 A/B/C | 22, si usan SSH | IP administrativa /32 |
| Catálogo A | 8082 | BFF, según ubicación y SG |
| Solicitudes B | 8081 | SG del BFF |
| BFF | 8080 | Integración API Gateway conservada de EP1 |

No abrir AMQP, gestión ni RDS a 0.0.0.0/0. Documentar la integración concreta de Gateway,
las reglas de salida y firewall del SO. Docker publica los puertos del contenedor, AWS SG
controla sus orígenes; mostrar ambos. No confiar solamente en UFW para puertos de Docker.
Los servicios internos mantienen validación JWT; los roles del negocio se aplican en BFF.
Por ello sus puertos deben estar accesibles solo desde el BFF.

## Endpoints y adaptación pendiente de React

Siempre usar la URL base de API Gateway y `Authorization: Bearer <token MSAL>`.

1. Administrador: `POST /v1/catalogo/categorias` con
   `{"nombre":"Redes EP2 P2","descripcion":"Prueba de mensajeria"}`.
2. Mostrar estado «Categoría creada; esperando disponibilidad en Solicitudes».
3. Consultar `GET /v1/solicitudes/categorias` al refrescar o cada 2 segundos mientras haya
   una categoría pendiente, con límite de espera y botón de reintento. Comparar `categoriaId`
   con `id` devuelto por Catálogo. Solo las categorías locales habilitan el selector.
4. `POST /v1/solicitudes` con
   `{"titulo":"Sin red","descripcion":"Prueba EP2","categoriaId":10,"prioridad":"ALTA"}`.
5. Si HTTP 409: refrescar copia local. Si HTTP 503 PUBLICACION_NO_CONFIRMADA: mostrar que
   la categoría quedó guardada y el eventId; no reenviar automáticamente la creación.

No se implementó React por falta de su carpeta. Si se detiene toda la aplicación Solicitudes
en P3, el endpoint local tampoco estará disponible; puede ejecutarse con
RABBITMQ_CONSUMER_ENABLED=false y reiniciarse después con true para detener solo el consumo.

## Límites y fallos

Confirmación del broker no equivale a persistencia del consumidor. La transacción JPA de
Catálogo finaliza antes de publicar; un fallo posterior deja la categoría guardada, como
informa el 503. Un timeout puede significar que el mensaje sí llegó: verificar eventId.
No hay outbox ni recuperación automática de la categoría que nunca se publicó. Reenviar
un POST puede generar duplicados o conflicto de nombre; no hacerlo a ciegas.

AUTO confirma al retornar el listener después del commit de saveAndFlush. Los fallos de
RDS se propagan para redelivery. Reentregas del mismo evento reutilizan categoriaId (merge
de la copia), pero no se ofrece exactamente-una-vez ni deduplicación general por eventId.
No hay DLQ/reintentos avanzados: un evento inválido de negocio puede repetirse; detener
consumidor e investigar. JSON que no pueda convertirse puede recibir rechazo fatal de Spring;
no existe garantía de conservación de mensajes inválidos sin DLQ. El contrato válido es el
alcance de las pruebas. Actualizaciones/bajas de categorías no se propagan, según alcance EP2.

## Fuentes técnicas

- [Instalación oficial Docker Ubuntu](https://docs.docker.com/engine/install/ubuntu/).
- [Confirmaciones y retornos Spring AMQP](https://docs.spring.io/spring-amqp/reference/amqp/template.html).
- [Permisos RabbitMQ](https://www.rabbitmq.com/docs/access-control).
- [Confirmaciones RabbitMQ](https://www.rabbitmq.com/docs/confirms).

Ver `EVIDENCIAS.md` para registrar resultados reales P1-P8 y preparar la presentación.
