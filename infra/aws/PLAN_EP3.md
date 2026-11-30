# Siguiente bloque de infraestructura

Actualización: reglas y RDS aplicadas con autorización del usuario el 30 de
noviembre de 2026. Ambas RDS disponibles, acceso público No y conexiones TLS
verificadas desde sus EC2 propietarias. Java y Docker instalados. Falta transferir
el paquete y arrancar servicios y brokers; el navegador bloquea la carga local
hasta habilitar el permiso de archivos de la extensión.

Región us-east-1, VPC vpc-04f10129800ed9615. Recursos creados:
Catálogo i-06e574c437acc5df1 y Solicitudes/BFF i-0f0fbfd20b3f8380a.

## Reglas preparadas

El script `configurar-red-ep3.sh` habilita exclusivamente estas comunicaciones:

| Destino | Puerto TCP | Origen |
|---|---|---|
| Catálogo sg-0c2e7770adcddc000 | 8082 | Solicitudes/BFF sg-0eb38ae0f8ae1f815 |
| Broker sg-0e07c0eaa28dc828a | 5672 y 9092 | Ambos SG de microservicios |
| Nuevo SG RDS Catálogo | 3306 | SG Catálogo |
| Nuevo SG RDS Solicitudes | 3306 | SG Solicitudes |

No agrega 0.0.0.0/0 ni publica BFF o gestión RabbitMQ. Se habilitó SSH temporal
desde CloudShell 54.89.198.182/32 en las tres EC2 de MesaTech y se restringió a ese
origen la regla SSH preexistente del broker. La integración de API sigue pendiente.

## Bases previstas

Dos instancias RDS MySQL Single AZ, db.t4g.micro, 20 GB gp3 cifrados,
acceso público No, grupo de subredes default-vpc-04f10129800ed9615,
grupos de seguridad exclusivos y nombres de base mesatech_catalogo /
mesatech_solicitudes. Comprobar disponibilidad y permisos del laboratorio
antes de lanzar. Usar contraseña maestra administrada por AWS si el laboratorio
permite Secrets Manager; no imprimir secretos en CloudShell o capturas.

No modificar la base ventas-pcfactory. Las nuevas instancias consumen el
presupuesto del laboratorio mientras están activas.

## Acceso para desplegar

Se necesita acceso SSH a las nuevas EC2 y al broker. Si se usa EC2 Instance
Connect, la clave temporal dura 60 segundos y el origen de SSH debe limitarse
al origen administrativo concreto. No se dispone todavía de la ubicación local
de la clave privada rabbit_mq; no se ha intentado leerla ni reemplazarla.

La aplicación de las reglas y el acceso temporal requieren confirmación en la
automatización del navegador. El script está preparado para revisar y ejecutar
ese bloque cuando se confirme.
