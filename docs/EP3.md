# Implementación de EP3

Actualización: 30 de noviembre de 2026, America/Santiago.

## Estado verificado

El backend compila con Java 17 y Spring Boot 4.1.1. El último `mvnw.cmd package`
terminó correctamente con 32 pruebas ejecutadas: Eventos 5, BFF 7, Solicitudes 11 y
Catálogo 9. Las pruebas de persistencia usan H2 y las de envío Kafka simulan el
broker. La aceptación adicional contra Kafka, RabbitMQ y RDS reales está
documentada en el [informe](ep3/Informe_EP3.pdf) y en
[la verificación](ep3/evidencias/verificacion.json).

React compiló en producción con `CI=true` y pasó siete pruebas. Se recuperó la
consulta del detalle v2 desde Todas las solicitudes, mostrando `versionApi` y
`esCerrada`, con tratamiento de error y cancelación al cerrar el detalle.

Se crearon dos EC2 nuevas Ubuntu 24.04, t3.small, disco gp3 cifrado de 16 GB e
IMDSv2 obligatorio. Las tres EC2 del laboratorio están en ejecución con las
comprobaciones de sistema e instancia correctas. Los tres JAR están activos
mediante systemd y ambos brokers aparecen saludables.

| Función | Recurso | Estado observado |
|---|---|---|
| Catálogo | i-06e574c437acc5df1 | Activo; privada 172.31.24.41 |
| Solicitudes y BFF | i-0f0fbfd20b3f8380a | Ambos activos; privada 172.31.30.31 |
| RabbitMQ y Kafka | i-0b33074e6c12bc95a | Ambos saludables; privada 172.31.22.97 |
| Kafka de otro código | i-0d0dc8f2c592bfc44 | Existente, sin modificar |
| RDS de otro proyecto | ventas-pcfactory | Existente, sin modificar |

VPC: `vpc-04f10129800ed9615`. Subred de las EC2:
`subnet-075349b9161714afa`, us-east-1b. Región: us-east-1.

Grupos de EC2: Catálogo `sg-0c2e7770adcddc000`, Solicitudes
`sg-0eb38ae0f8ae1f815`. Broker: `sg-0e07c0eaa28dc828a`.
El broker tiene IP privada `172.31.22.97`. Se restringió el SSH de los tres
destinos a `54.89.198.182/32`, origen temporal de CloudShell, y se verificó acceso
por EC2 Instance Connect. Este origen debe revisarse si cambia la sesión de
CloudShell. **Las tres reglas temporales se retiraron al finalizar** (E21); los
grupos de MesaTech ya no tienen entrada SSH. Para administrar de nuevo se debe
autorizar un origen /32 y publicar una clave efímera de EC2 Instance Connect.

## Avance de infraestructura verificado

Ambas RDS están disponibles con MySQL 8.4.11, db.t4g.micro, Single AZ,
20 GB gp3 cifrados y acceso público deshabilitado. Los secretos maestros están
administrados por AWS y activos. No se guardaron sus valores en este repositorio.

| Propietario | Instancia RDS | Endpoint | SG exclusivo |
|---|---|---|---|
| Catálogo | mesatech-ep3-catalogo | mesatech-ep3-catalogo.ctf8uj13icdj.us-east-1.rds.amazonaws.com | sg-01d7451f7039723cf |
| Solicitudes | mesatech-ep3-solicitudes | mesatech-ep3-solicitudes.ctf8uj13icdj.us-east-1.rds.amazonaws.com | sg-0fc5abc57aa554a5a |

Las siete reglas internas están aplicadas: Catálogo 8082 desde Solicitudes/BFF;
broker 5672 y 9092 desde cada microservicio; cada RDS 3306 exclusivamente desde
su EC2 propietaria. No se abrieron esos puertos a Internet.

Se instaló Java en Catálogo y Solicitudes, y Docker y Compose en el broker.
Se conectó desde cada EC2 a su propia RDS con verificación de certificado TLS:
`SELECT DATABASE(), VERSION()` devolvió las bases respectivas y versión 8.4.11;
ambas conexiones negociaron `TLS_AES_256_GCM_SHA384`.

Se preparó `output/ep3/mesatech-ep3-deploy.tar.gz`, generado mediante
`python infra/aws/empaquetar.py`, con los tres JAR y scripts, sin `.env` ni claves.
Se transfirió a las tres EC2 y se comprobó su SHA-256:
`fd9f463acff815c8f7b74a0de86d4e9f09a61ee7ad12f861cbcc0e01d9532eb7`.
Se instaló además la actualización del BFF con CORS. Los JAR se encuentran en
`/opt/mesatech/{catalogo,solicitudes,bff}/app.jar`; los entornos están fuera de Git
en `/etc/mesatech/` con permisos 600.

La API publicada es `https://dv6tqzx3t7.execute-api.us-east-1.amazonaws.com`,
integrada al BFF por VPC link `v30gob` y ALB interno `mesatech-ep3-interno`.
Las rutas ANY v1/v2 exigen JWT del tenant existente. Sólo las preconsultas OPTIONS
v1/v2 usan NONE; se verificó OPTIONS 200 y GET sin token 401. El BFF aplica CORS
a localhost:3000 y conserva validación JWT y roles en las operaciones de negocio.
El frontend local usa esa URL en su `.env.local`, excluido de Git.

## Reconstruir la continuidad de EP2

1. Crear dos instancias RDS MySQL distintas: `mesatech-ep3-catalogo` y
   `mesatech-ep3-solicitudes`. Configurar acceso público deshabilitado y grupos
   separados que acepten 3306 exclusivamente desde la EC2 propietaria.
2. Habilitar Catálogo 8082 desde el grupo de Solicitudes/BFF. Solicitudes 8081
   se utiliza por localhost desde el BFF instalado en la misma EC2.
3. Habilitar AMQP 5672 y Kafka 9092 en el broker exclusivamente desde los dos
   grupos de los microservicios. El acceso administrativo 22 y 15672 debe quedar
   limitado al origen administrativo autorizado. No publicar 9093 ni 19092.
4. Conectar API Gateway al BFF mediante una integración que permita restringir
   su red de entrada. Definir y documentar esa integración antes de publicar 8080.
5. Instalar Docker con `infra/rabbitmq/instalar-docker-ubuntu.sh`. Usar el Compose
   unificado de EP3; no iniciar simultáneamente los dos Compose del repositorio.
6. En EC2 del broker, copiar `infra/brokers/.env.example` a `.env`, completar la
   IP privada y una contraseña administrativa. Ejecutar:

   ```bash
   cd infra/brokers
   docker compose up -d
   docker compose ps
   python3 ../rabbitmq/configurar.py
   bash crear-topicos.sh
   ```

7. Configurar usuarios RabbitMQ `catalogo_pub` y `solicitudes_cons`, vhost
   `mesatech`, exchange durable `catalogo.exchange`, cola durable
   `solicitudes.catalogo.queue` y binding `categoria.creada` con el configurador.
8. Compilar desde la raíz del monorepo. El módulo compartido `eventos` debe
   acompañar la compilación de los microservicios:

   ```powershell
   $env:MESATECH_LOG_DIR='target/logs'
   .\mvnw.cmd clean package
   ```

9. Transferir los JAR y los scripts a las EC2. En cada destino, ejecutar
   `bash infra/instalar-servicio.sh catalogo`, `solicitudes` o `bff` según corresponda.
   Instalar Java 17 antes de iniciar los servicios.
10. Crear `/etc/mesatech/NOMBRE.env` a partir de los ejemplos de cada componente,
    completar endpoints RDS, credenciales, Entra ID y brokers, y aplicar modo 600.
    Java no carga automáticamente archivos `.env`. Iniciar con
    `sudo systemctl enable --now mesatech@NOMBRE`.
11. El frontend está en la carpeta hermana `MesaTechFrontend`. Mantener Entra ID
    y actualizar `REACT_APP_API_BASE_URL` a la nueva API. Para localhost mantener
    el redirect URI registrado `http://localhost:3000/`. Reiniciar React tras
    cambiar su entorno. Configurar CORS en API Gateway para el origen del frontend.

## Contrato Kafka y procesamiento

| Operación | Tópico | Grupo | Tabla destino |
|---|---|---|---|
| Crear solicitud | mesatech.solicitudes.creadas | mesatech-solicitudes-atencion | solicitud_atencion |
| Cambiar estado | mesatech.solicitudes.estado | mesatech-solicitudes-historial | solicitud_historial_estado |
| Renombrar prioridad | mesatech.catalogo.prioridad | mesatech-catalogo-auditoria | prioridad_auditoria |

Cada tópico tiene tres particiones. DLQ: `mesatech.eventos.dlq`, también tres
particiones. El laboratorio usa un broker KRaft y réplica 1, sin ZooKeeper;
no ofrece alta disponibilidad frente a la pérdida del broker.

Los JSON usan `eventId` UUID, `timestamp` ISO 8601 UTC, `tipo` y `entidadId`.
`entidadId` corresponde al solicitudId o prioridadId de la operación y se envía
como key decimal. Los atributos específicos son `prioridad`,
`estadoAnterior`/`estadoNuevo` y `nombreAnterior`/`nombreNuevo`.

La API existente llama al nombre de prioridad `nivel`. Su PUT
`/v1/catalogo/prioridades/{id}` produce el evento de renombrado sin cambiar ese
contrato. Se conservan los estados EP2 CREADA, ASIGNADA y CANCELADA; el contrato
de eventos también admite ABIERTA para los escenarios de la guía.

Las reglas se aplican en servicios transaccionales. ALTA, sin distinguir
mayúsculas, produce ATENCION_PREFERENTE; las demás prioridades no vacías producen
ATENCION_NORMAL. RESUELTA y CERRADA producen SALIO_DE_ATENCION; otros estados
admitidos producen EN_SEGUIMIENTO. Nombres iguales tras trim e ignoreCase
producen CORRECCION_FORMATO; distintos producen REQUIERE_REVISION.

Los listeners validan JSON y Jakarta Validation antes del servicio. Si el evento
es inválido, esperan confirmación de la DLQ antes del ACK. Si falla RDS no hacen
ACK. DefaultErrorHandler reintenta tres veces con espera de 1000 ms y después
deriva a DLQ; si esta publicación falla, no confirma la recuperación.

Los cambios de dominio y su evento se guardan juntos en `evento_outbox`. Un
despachador publica los pendientes, espera confirmación y los elimina. Una caída
entre publicación y eliminación puede duplicar el evento; cada tabla destino
deduplica por eventId. Ejecutar una sola instancia del despachador por servicio
en este laboratorio. No se declara entrega exactamente una vez entre RDS y Kafka.

## Logs y trazabilidad

El servicio systemd define directorios distintos para evitar dos procesos
escribiendo el mismo archivo: `/var/log/mesatech/catalogo/operacion.log` y
`/var/log/mesatech/solicitudes/operacion.log`. El nombre y formato son comunes:
fecha UTC, servicio, grupo, tópico, partición, offset, key, eventId, resultado y
motivo. Se rotan por fecha y tamaño. Consultar:

```bash
grep 'eventId=UUID_DEL_EVENTO' /var/log/mesatech/solicitudes/operacion.log
sudo journalctl -u mesatech@solicitudes --since '10 minutes ago'
```

No incluir tokens, contraseñas ni archivos `.env` en capturas, Git o informe.

## Pruebas de aceptación ejecutadas

Ejecutar los scripts siguientes EN EL BROKER, desde la raíz del monorepo, con
consumidores activos. Cada envío genera UUID nuevos y entrega el manifiesto JSONL.

```bash
mkdir -p evidencias
python3 pruebas/ep3/enviar.py reglas > evidencias/reglas.jsonl
python3 pruebas/ep3/enviar.py validacion > evidencias/validacion.jsonl
bash infra/brokers/snapshot-lag.sh > evidencias/basal-c1.txt
python3 pruebas/ep3/enviar.py lote --cantidad 300 > evidencias/lote-c1.jsonl
bash infra/brokers/snapshot-lag.sh > evidencias/pico-c1.txt
```

Para observar lag configurar `KAFKA_DELAY_MS=500` solo en Solicitudes,
`KAFKA_DELAY_TOPIC=mesatech.solicitudes.creadas` y `KAFKA_CONCURRENCY=1`.
Reiniciar el servicio y esperar su asignación antes de medir. Capturar nuevamente
cuando lag vuelva a cero. Repetir desde lag cero con concurrency 3 y UUID nuevos;
guardar basal, pico y recuperado, miembros y asignaciones. Se midió duración desde
el inicio del envío hasta la primera muestra de lag cero, además del tiempo desde
el pico observado. La tasa nominal total es 300/duración. El generador
también envía diez eventos a cada uno de los otros dos tópicos para comprobar que
continúan operativos. Finalmente restaurar el retardo a cero.

| Evidencia | Captura o archivo necesario | Estado |
|---|---|---|
| Inventario EC2 | Nombres, IDs, estado y comprobaciones | Captura inicial guardada |
| RDS independientes | Dos IDs, endpoints distintos, acceso público No | Verificado con capturas E06 a E08 |
| Reglas de red | SG origen de 3306, 5672, 9092 y 8082 | Aplicadas y capturadas E04 |
| Brokers | Compose saludable, topología Rabbit y tópicos con 3 particiones | E13 y E16 |
| Continuidad EP2 | React, categoría replicada, solicitud, v1/v2 y 401 | E10–E12, E15–E16 |
| Tres reglas | Dos resultados por regla, productor, fila RDS y log | Ocho operaciones desde React; trazabilidad.csv |
| Validación | Inválido y válido misma key en cada tópico, DLQ y RDS | E09 y E17; nueve filas válidas y tres DLQ sin fila |
| Lag | Basal, pico y recuperado para concurrencia 1 y 3 | E18–E19; 300 altas en cada ejecución controlada |
| Entrega | Commit evaluado, seis JSON, versiones y operacion.log real | docs/ep3; ver ENTREGA.md |

Los lotes controlados terminaron con lag cero: concurrencia 1, 171,48 s y
1,75 eventos/s; concurrencia 3, 70,82 s y 4,24 eventos/s. Ambos usan retardo de
500 ms y 300 altas con keys distribuidas, además de diez eventos en cada tópico
restante. El primer c3 coincidió con dos altas React, por lo que se conservó como
preliminar y se repitió aislado. Las asignaciones son un miembro con tres
particiones frente a tres miembros con una partición cada uno.

En particiones sin primer commit, Kafka muestra CURRENT/LAG como `-`. El parser
de verificación conserva el original y calcula el pendiente como LOG-END menos
el offset inicial 0; omitir esas filas subestimaría el pico de c1. Los JSON
originales, asignaciones y todas las muestras están incluidos. El retardo final
es 0 y la concurrencia de Solicitudes se dejó en 3.

Se verificaron 300/300 UUID del lote aislado c3 en RDS, más 10/10 por cada uno de
los otros dos flujos. El estado final tiene 905 filas de atención, 37 de historial,
35 de auditoría y ambas outbox vacías. La categoría 1 «Soporte EP3» coincide en
Catálogo y `categorias_locales` de Solicitudes. RabbitMQ conserva un consumidor y
cero mensajes pendientes.

Para reproducir la comprobación de los archivos descargados, sin contactar AWS:

```powershell
python docs/ep3/verificar_evidencias.py
```

El CSV incluye evento completo, esperado, obtenido, UUID, tópico, key, partición,
offset, fila RDS, archivo y número de línea exacta del log. Los archivos de
CloudShell bajo `docs/ep3/evidencias/aws/` documentan la ejecución y necesitan una
sesión AWS válida y acceso SSH temporal para repetirse; no contienen claves ni
valores de contraseñas. Los ZIP preservan las exportaciones originales.

Para cruzar resultados, usar `pruebas/ep3/evidencias.sql` en la base que indica
cada consulta. Por cada caso registrar entrada, esperado, obtenido, eventId,
key, partición, offset, decisión, fila destino, línea exacta de log y captura.
La validación de consumidor no comprueba la existencia de la entidad original:
las fixtures permiten probar las proyecciones independientemente del CRUD.

## Fuentes técnicas

- Guía PDF facilitada por el usuario, páginas 1 a 7; documento orientativo de EP3.
- Spring Kafka, manejo de errores: https://docs.spring.io/spring-kafka/reference/kafka/annotation-error-handling.html
- Apache Kafka, imagen Docker oficial: https://kafka.apache.org/41/getting-started/docker/

El registro de capturas y el informe se mantienen en `docs/ep3/`.
