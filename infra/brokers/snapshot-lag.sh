#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
date -u +%FT%TZ
for group in mesatech-solicitudes-atencion mesatech-solicitudes-historial mesatech-catalogo-auditoria; do
  docker compose exec -T kafka /opt/kafka/bin/kafka-consumer-groups.sh \
    --bootstrap-server kafka:19092 --describe --group "$group"
  docker compose exec -T kafka /opt/kafka/bin/kafka-consumer-groups.sh \
    --bootstrap-server kafka:19092 --describe --group "$group" --members --verbose
done
