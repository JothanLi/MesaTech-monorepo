# MesaTech Backend Monorepo

## Evaluación parcial 3

Kafka agrega atención de solicitudes, historial de estados y auditoría de prioridades.
Incluye outbox transaccional, validación antes del servicio, DLQ, reintentos y logs UTC.

- [Implementación, recuperación AWS y pruebas EP3](docs/EP3.md)
- [Informe y capturas del proceso](docs/ep3/informe.html)
- [Brokers RabbitMQ y Kafka](infra/brokers/compose.yaml)
- [Seis JSON y generador de pruebas](pruebas/ep3/)

Compilar desde la raíz, o usar `-pl microservicios/catalogo -am` para incluir el
nuevo módulo compartido `eventos`. El despliegue AWS y sus evidencias están en curso.

## Evaluación parcial 2

Catálogo publica categorías en RabbitMQ; Solicitudes las persiste en su RDS independiente
y las ofrece por el BFF en `GET /v1/solicitudes/categorias`. Las solicitudes nuevas aceptan
`categoriaId` y requieren que la categoría ya haya sido recibida.

- [Guía EP2: arquitectura, variables, compilación, despliegue y contrato](docs/EP2.md)
- [Pruebas P1-P8, informe y guion de presentación](docs/EVIDENCIAS.md)
- [Docker Compose del broker](infra/rabbitmq/compose.yaml)

Estado: adaptación del backend; despliegue AWS, evidencias reales e integración React
pendientes. El frontend no estaba en el material proporcionado. Las variables DB_URL,
DB_USER, DB_PASSWORD y credenciales RabbitMQ son obligatorias en cada microservicio;
copiar los `.env.example` por componente. Java no carga `.env` automáticamente: exportar
las variables o usar el servicio systemd incluido. Las pruebas usan H2 y mocks, no AWS.

Este repositorio reúne los tres componentes backend de MesaTech como proyectos Spring Boot independientes.

## Estructura

- `bff/` — Backend for Frontend, puerto 8080
- `microservicios/solicitudes/` — Microservicio de Solicitudes, puerto 8081
- `microservicios/catalogo/` — Microservicio de Catálogo, puerto 8082

## Arquitectura

API Gateway -> BFF :8080 -> Solicitudes :8081 / Catálogo :8082 -> RDS

El BFF no accede directamente a la base de datos.

## Build

Desde la raíz, en Windows:

```powershell
.\mvnw.cmd clean package
```

O individualmente:

```powershell
cd bff
.\mvnw.cmd clean package

cd ..\microservicios\solicitudes
.\mvnw.cmd clean package

cd ..\catalogo
.\mvnw.cmd clean package
```

## Variables de entorno principales

### BFF
- `SERVER_PORT` (default 8080)
- `SOLICITUDES_URL` (default http://localhost:8081)
- `CATALOGO_URL` (default http://localhost:8082)
- `ENTRA_ISSUER`
- `ENTRA_AUDIENCE`

### Solicitudes
- `SERVER_PORT` (default 8081)
- `DB_URL`
- `DB_USER`
- `DB_PASSWORD`
- `ENTRA_ISSUER`
- `ENTRA_AUDIENCE`

### Catálogo
- `SERVER_PORT` (default 8082)
- `DB_URL`
- `DB_USER`
- `DB_PASSWORD`
- `ENTRA_ISSUER`
- `ENTRA_AUDIENCE`
