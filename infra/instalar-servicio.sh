#!/usr/bin/env bash
# En EC2 A: catalogo; en EC2 B: solicitudes y bff. No modifica archivos .env existentes.
set -euo pipefail
cd "$(dirname "$0")/.."
service="${1:?Uso: bash infra/instalar-servicio.sh catalogo|solicitudes|bff}"
case "$service" in
  catalogo|solicitudes) jar="microservicios/$service/target/mesatech-$service-0.0.1-SNAPSHOT.jar" ;;
  bff) jar="bff/target/mesaTech-bff-0.0.1-SNAPSHOT.jar" ;;
  *) echo 'Servicio desconocido' >&2; exit 1 ;;
esac
test -f "$jar"
sudo install -d -o ubuntu -g ubuntu "/opt/mesatech/$service" "/var/log/mesatech/$service"
sudo install -d -m 700 /etc/mesatech
sudo install -m 644 "$jar" "/opt/mesatech/$service/app.jar"
sudo install -m 644 infra/mesatech@.service /etc/systemd/system/mesatech@.service
sudo systemctl daemon-reload
echo "Completar /etc/mesatech/$service.env (chmod 600); luego sudo systemctl enable --now mesatech@$service"
