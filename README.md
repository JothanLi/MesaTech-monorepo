# MesaTech Backend Monorepo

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

No versionar contraseñas, tokens ni archivos `.env` reales.
