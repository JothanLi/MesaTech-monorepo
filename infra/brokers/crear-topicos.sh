#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
for topic in mesatech.solicitudes.creadas mesatech.solicitudes.estado mesatech.catalogo.prioridad mesatech.eventos.dlq; do
  docker compose exec -T kafka /opt/kafka/bin/kafka-topics.sh \
    --bootstrap-server kafka:19092 --create --if-not-exists \
    --topic "$topic" --partitions 3 --replication-factor 1 \
    --config retention.ms=604800000
  docker compose exec -T kafka /opt/kafka/bin/kafka-topics.sh \
    --bootstrap-server kafka:19092 --describe --topic "$topic"
done
