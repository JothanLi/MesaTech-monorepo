"""Ejecutar en EC2 C; usa Kafka CLI del contenedor, sin librerías Python externas."""
import argparse
import datetime as dt
import json
from pathlib import Path
import subprocess
import sys
import uuid

ROOT = Path(__file__).resolve().parents[2]
COMPOSE = ROOT / 'infra' / 'brokers' / 'compose.yaml'
TOPICS = {
    'creadas': 'mesatech.solicitudes.creadas',
    'estado': 'mesatech.solicitudes.estado',
    'prioridad': 'mesatech.catalogo.prioridad',
}


def event(kind, entity_id, **fields):
    return dict(eventId=str(uuid.uuid4()), timestamp=dt.datetime.now(dt.timezone.utc).isoformat(),
                tipo=kind, entidadId=entity_id, **fields)


def batches(mode, count):
    if mode == 'validacion':
        for flow in TOPICS:
            # Primero inválido, luego válido; ambas entradas conservan la misma key.
            values = []
            for suffix in ('invalido', 'valido'):
                data = json.loads((ROOT / 'pruebas' / 'ep3' / 'json' / f'{flow}-{suffix}.json').read_text(encoding='utf-8'))
                data['eventId'] = str(uuid.uuid4())
                data['timestamp'] = dt.datetime.now(dt.timezone.utc).isoformat()
                values.append(data)
            yield TOPICS[flow], values
    elif mode == 'reglas':
        yield TOPICS['creadas'], [event('solicitud.creada', 9001, prioridad=p) for p in ('aLtA', 'BAJA')]
        yield TOPICS['estado'], [event('solicitud.estado', 9001, estadoAnterior='EN_PROCESO', estadoNuevo=s)
                                for s in ('RESUELTA', 'EN_PROCESO')]
        yield TOPICS['prioridad'], [event('prioridad.nombre', 9002, nombreAnterior=a, nombreNuevo=b)
                                   for a, b in [(' Alta ', 'ALTA'), ('BAJA', 'ALTA')]]
    else:
        # Las otras dos colas siguen recibiendo mientras la primera presenta retardo.
        yield TOPICS['creadas'], [event('solicitud.creada', 10000+i, prioridad='ALTA') for i in range(count)]
        yield TOPICS['estado'], [event('solicitud.estado', 20000+i, estadoAnterior='ABIERTA', estadoNuevo='EN_PROCESO')
                                for i in range(10)]
        yield TOPICS['prioridad'], [event('prioridad.nombre', 30000+i, nombreAnterior='BAJA', nombreNuevo='ALTA')
                                   for i in range(10)]


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('modo', choices=['validacion', 'reglas', 'lote'])
    parser.add_argument('--cantidad', type=int, default=300)
    parser.add_argument('--dry-run', action='store_true', help='Valida/genera JSON sin enviar al broker')
    args = parser.parse_args()
    if not 1 <= args.cantidad <= 10000:
        parser.error('--cantidad debe estar entre 1 y 10000')
    for topic, events in batches(args.modo, args.cantidad):
        lines = ''.join(f"{e['entidadId']}\t{json.dumps(e, ensure_ascii=False)}\n" for e in events)
        if not args.dry_run:
            subprocess.run(['docker', 'compose', '-f', str(COMPOSE), 'exec', '-T', 'kafka',
                '/opt/kafka/bin/kafka-console-producer.sh', '--bootstrap-server', 'kafka:19092',
                '--topic', topic, '--property', 'parse.key=true', '--property', 'key.separator=\t',
                '--producer-property', 'acks=all'], input=lines, text=True, encoding='utf-8', check=True)
        for e in events:
            print(json.dumps({'topico': topic, 'key': str(e['entidadId']), **e}, ensure_ascii=False))


if __name__ == '__main__':
    main()
