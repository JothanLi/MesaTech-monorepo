#!/usr/bin/env bash
# Ejecutar en CloudShell us-east-1 después de aprobar las reglas descritas.
# No habilita acceso público a las bases ni a los brokers.
set -euo pipefail
export AWS_DEFAULT_REGION=us-east-1
VPC=vpc-04f10129800ed9615
CAT=sg-0c2e7770adcddc000
SOL=sg-0eb38ae0f8ae1f815
BROKER=sg-0e07c0eaa28dc828a

get_or_create() {
  local name="$1" group
  group=$(aws ec2 describe-security-groups --filters "Name=vpc-id,Values=$VPC" "Name=group-name,Values=$name" --query 'SecurityGroups[0].GroupId' --output text)
  if [[ "$group" == None ]]; then
    group=$(aws ec2 create-security-group --group-name "$name" --description "MesaTech EP3 RDS privado" --vpc-id "$VPC" --query GroupId --output text)
  fi
  printf '%s' "$group"
}
allow() {
  local dest="$1" port="$2" source="$3" message
  if message=$(aws ec2 authorize-security-group-ingress --group-id "$dest" --protocol tcp --port "$port" --source-group "$source" 2>&1); then
    printf 'Regla agregada destino=%s puerto=%s origen=%s\n' "$dest" "$port" "$source"
  elif [[ "$message" == *InvalidPermission.Duplicate* ]]; then
    printf 'Regla ya existente destino=%s puerto=%s origen=%s\n' "$dest" "$port" "$source"
  else
    printf '%s\n' "$message" >&2; return 1
  fi
}
CAT_DB=$(get_or_create mesatech-ep3-rds-catalogo)
SOL_DB=$(get_or_create mesatech-ep3-rds-solicitudes)
allow "$CAT" 8082 "$SOL"
for port in 5672 9092; do
  allow "$BROKER" "$port" "$CAT"
  allow "$BROKER" "$port" "$SOL"
done
allow "$CAT_DB" 3306 "$CAT"
allow "$SOL_DB" 3306 "$SOL"
printf 'CAT_DB_SG=%s\nSOL_DB_SG=%s\n' "$CAT_DB" "$SOL_DB"
aws ec2 describe-security-groups --group-ids "$CAT" "$SOL" "$BROKER" "$CAT_DB" "$SOL_DB" \
  --query 'SecurityGroups[].{Id:GroupId,Name:GroupName,Ingress:IpPermissions}' --output json --no-cli-pager
