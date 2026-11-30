# Entrega EP3 — MesaTech Cloud

Código backend evaluado: `139eec416d155cf0f439f2c63702e566714eee44`.
Código React evaluado: `e348100ad07f25fbcf80b4b38804b9869fd0f44f`.
Ambos repositorios se guardaron en la rama local `codex/ep3-reconstruccion`.
El commit documental posterior agrega las evidencias sin cambiar esos JAR.

## Archivos de entrega

- `Informe_EP3.pdf`: informe de 33 páginas con 21 capturas reales, procedimientos,
  versiones, propietarios de RDS, resultados y mediciones.
- `informe.html`, `registro.json`, `generar_informe.py`: versión editable y fuentes
  para regenerar el informe. El generador necesita ReportLab y Arial de Windows.
- `evidencias/trazabilidad.csv`: 20 casos, con entradas, esperado y obtenido,
  eventId, key, tópico, partición, offset, fila RDS y línea exacta de log.
- `evidencias/verificacion.json`: cruces comprobados y lag por partición.
- `evidencias/pruebas-locales.json`: 32 pruebas backend, siete React y hashes JAR.
- `evidencias/aws/`: manifiestos, snapshots RDS, logs reales por servicio,
  topología, versiones y scripts utilizados desde CloudShell.
- `../../pruebas/ep3/json/`: seis JSON, uno válido y uno inválido por tópico.
- `../../infra/brokers/`: Compose, tópicos y consulta de grupos.
- `../EP3.md`: procedimiento de reconstrucción y operación.

El respaldo `output/ep3/MesaTech_EP3_entrega.zip` incluye las fuentes versionadas
de backend y frontend, documentación y evidencias. Incluye `commits.json` con los
HEAD de ambos repositorios y un SHA-256 junto al ZIP. No incluye JAR, `.env`,
claves privadas ni `node_modules`; se recompila con los comandos del procedimiento.

## Estado comprobado

API: `https://dv6tqzx3t7.execute-api.us-east-1.amazonaws.com`.
React local: `http://localhost:3000`, sesión Administrador verificada.
El frontend usa la URL nueva en `.env.local`, fuera de Git.

Se verificó creación de categoría en React, réplica RabbitMQ a RDS Solicitudes,
dos altas, cuatro cambios de estado, dos renombres de prioridad, detalle v2 y
rechazo 401 sin token. Los seis resultados de las reglas tienen fila RDS y log.
Los tres inválidos están en DLQ sin escritura RDS; los válidos siguientes se
guardaron con la misma key y partición.

Con retardo de 500 ms y 300 altas controladas, c1 recuperó lag cero en 171,48 s
y c3 en 70,82 s. Se conservan tanto la primera ejecución c3, que coincidió con
dos altas React, como su repetición aislada usada en la comparación. El retardo
final es cero y la concurrencia final es tres. Los otros dos grupos procesaron
sus diez eventos por lote.

Las dos RDS son privadas e independientes. Catálogo, Solicitudes y BFF están
activos; Kafka y RabbitMQ saludables. Se retiraron las tres reglas SSH temporales.
Los valores de credenciales permanecen fuera del repositorio; la administración
futura requiere habilitar un origen SSH /32 autorizado y una clave efímera.

## Comprobación de evidencia y respaldo

```powershell
python docs/ep3/verificar_evidencias.py
python infra/aws/empaquetar-entrega.py
python -m zipfile -t output/ep3/MesaTech_EP3_entrega.zip
```

Los registros originales se conservan en los ZIP de evidencia, incluyendo el
parser inicial que omitía particiones sin primer commit. El verificador corrige
esa omisión a partir de las salidas originales, conserva el guion y calcula el
pendiente desde offset inicial 0. El pico c1 correcto observado es 278, no 70.
Las tasas informadas incluyen las herramientas CLI y el muestreo del laboratorio.
