"""Cruza los archivos observados en AWS; no fabrica resultados ni ejecuta envíos."""
import csv
import json
import re
from pathlib import Path

BASE = Path(__file__).resolve().parent
AWS = BASE / 'evidencias' / 'aws'
data = json.loads((AWS / 'mesatech-rds-resultados.json').read_text())
logs = []
for service in ('catalogo', 'solicitudes'):
    for number, line in enumerate((AWS / f'{service}-operacion.log').read_text().splitlines(), 1):
        fields = dict(re.findall(r'(\w+)=([^ ]+)', line))
        fields.update(linea=line, numero=number, archivo=f'{service}-operacion.log')
        logs.append(fields)
tables = {
    'mesatech.solicitudes.creadas': ('solicitudes', 'solicitud_atencion'),
    'mesatech.solicitudes.estado': ('solicitudes', 'solicitud_historial_estado'),
    'mesatech.catalogo.prioridad': ('catalogo', 'prioridad_auditoria'),
}
rows = {r['event_id']: dict(tabla=t, base=n, **r)
        for n, t in tables.values() for r in data[n][t]}
dlq = (AWS / 'dlq.txt').read_text()
traces = []

def expected(event):
    if event['tipo'] == 'solicitud.creada':
        if not str(event.get('prioridad', '')).strip():
            return 'RECHAZADO_DLQ', 'prioridad_obligatoria'
        return 'GUARDADO', ('ATENCION_PREFERENTE' if event['prioridad'].strip().upper() == 'ALTA' else 'ATENCION_NORMAL')
    if event['tipo'] == 'solicitud.estado':
        if event['estadoNuevo'] == 'INEXISTENTE':
            return 'RECHAZADO_DLQ', 'estadoAnterior_o_estadoNuevo_invalido'
        return 'GUARDADO', ('SALIO_DE_ATENCION' if event['estadoNuevo'] in ('RESUELTA', 'CERRADA') else 'EN_SEGUIMIENTO')
    if not event.get('nombreAnterior', '').strip() or not event.get('nombreNuevo', '').strip():
        return 'RECHAZADO_DLQ', 'nombres_obligatorios'
    same = event['nombreAnterior'].strip().casefold() == event['nombreNuevo'].strip().casefold()
    return 'GUARDADO', ('CORRECCION_FORMATO' if same else 'REQUIERE_REVISION')

for event in data['manifiesto']:
    event_id = event['eventId']
    matches = [x for x in logs if x.get('eventId') == event_id and x.get('grupo') != 'productor']
    assert len(matches) == 1, ('log consumidor', event_id)
    log = matches[0]
    status, decision = expected(event)
    assert (log['resultado'], log['motivo']) == (status, decision), event_id
    invalid = log['resultado'] == 'RECHAZADO_DLQ'
    assert (event_id not in rows and event_id in dlq) if invalid else event_id in rows
    assert log['key'] == str(event['entidadId'])
    if not invalid:
        assert rows[event_id]['decision'] == log['motivo']
    traces.append(dict(escenario='validacion' if event_id in dlq or event_id in {
        e['eventId'] for e in data['manifiesto'][6:]} else 'reglas',
        entrada=event, esperado=decision, obtenido=log['resultado'],
        fila_rds=rows.get(event_id), **log))

# La pareja inválido/válido mantiene key y partición, y avanza un offset.
for invalid_event, valid_event in zip(data['manifiesto'][6::2], data['manifiesto'][7::2]):
    a, b = [next(x for x in traces if x['eventId'] == e['eventId'])
            for e in (invalid_event, valid_event)]
    assert a['obtenido'] == 'RECHAZADO_DLQ' and b['obtenido'] == 'GUARDADO'
    assert a['key'] == b['key'] and a['particion'] == b['particion']
    assert int(b['offset']) == int(a['offset']) + 1

domain = [x for x in logs if x.get('grupo') == 'productor' and x.get('key') in ('1', '2')]
for producer in domain:
    event_id = producer['eventId']
    consumer = next(x for x in logs if x.get('eventId') == event_id and x.get('resultado') == 'GUARDADO')
    row = rows[event_id]
    event = {'tipo': {'solicitud_atencion': 'solicitud.creada',
                      'solicitud_historial_estado': 'solicitud.estado',
                      'prioridad_auditoria': 'prioridad.nombre'}[row['tabla']],
             'prioridad': row.get('prioridad'), 'estadoAnterior': row.get('estado_anterior'),
             'estadoNuevo': row.get('estado_nuevo'), 'nombreAnterior': row.get('nombre_anterior'),
             'nombreNuevo': row.get('nombre_nuevo')}
    assert expected(event) == ('GUARDADO', row['decision']), event_id
    assert all(producer[k] == consumer[k] for k in ('topico', 'particion', 'offset', 'key'))
    assert row['decision'] == consumer['motivo']
    traces.append(dict(escenario='react_dominio', entrada={k: v for k, v in row.items()
                       if k not in ('base', 'tabla')}, esperado=row['decision'],
                       obtenido='GUARDADO', fila_rds=row, productor=producer, **consumer))
assert len(domain) == 8, 'Deben existir dos altas, cuatro estados y dos renombres desde React'
assert {x['motivo'] for x in traces if x['escenario'] == 'react_dominio'} == {
    'ATENCION_PREFERENTE', 'ATENCION_NORMAL', 'EN_SEGUIMIENTO',
    'SALIO_DE_ATENCION', 'CORRECCION_FORMATO', 'REQUIERE_REVISION'}
assert all(not data[n]['evento_outbox'] for n in ('catalogo', 'solicitudes'))
for batch in ('lote-c1', 'lote-c3'):
    events = [json.loads(line) for line in (AWS/f'{batch}.jsonl').read_text().splitlines()]
    assert len(events) == 320
    assert all(e['eventId'] in rows for e in events), batch

def lag_rows(snapshot):
    """Conservar '-' como no confirmado y calcular pendiente desde offset inicial 0.

    Los tópicos del laboratorio son nuevos y no hubo expiración/retención.
    No omitir particiones sin primer commit: eso subestima el lag inicial.
    """
    result = []
    for line in snapshot['raw'].splitlines():
        f = line.split()
        if len(f) < 7 or not f[2].isdigit() or not f[4].isdigit():
            continue
        current = int(f[3]) if f[3].isdigit() else None
        end = int(f[4])
        result.append(dict(group=f[0], topic=f[1], partition=int(f[2]),
            current=current, end=end, lag_original=f[5],
            lag=end - (current or 0), calculado_sin_commit=current is None,
            consumer=f[6]))
    return result

original = json.loads((AWS / 'mesatech-lag-resultados.json').read_text())
control_path = AWS / 'mesatech-lag-c3-control.json'
trials = [original[0], json.loads(control_path.read_text())[0] if control_path.exists() else original[1]]
lag_report = []
for trial in trials:
    snapshots = [trial['basal'], *trial['samples']]
    parsed = [dict(utc=s['utc'], monotonic=s['monotonic'], rows=lag_rows(s)) for s in snapshots]
    def total(s): return sum(r['lag'] for r in s['rows'] if r['group'] == 'mesatech-solicitudes-atencion')
    peak = max(parsed[1:], key=total)
    assert total(parsed[0]) == 0 and total(parsed[-1]) == 0 and total(peak) > 0
    first_end = sum(r['end'] for r in parsed[0]['rows'] if r['group'] == 'mesatech-solicitudes-atencion')
    last_end = sum(r['end'] for r in parsed[-1]['rows'] if r['group'] == 'mesatech-solicitudes-atencion')
    # La primera ejecución c3 coexistió con dos altas desde React; se conserva
    # como evidencia preliminar y se sustituye por la ejecución aislada.
    if trial['concurrency'] == 1 or control_path.exists():
        assert last_end - first_end == 300, ('volumen controlado', last_end-first_end)
    seconds = parsed[-1]['monotonic'] - peak['monotonic']
    lag_report.append(dict(concurrency=trial['concurrency'], basal=parsed[0], pico=peak,
        recuperado=parsed[-1], pico_total=total(peak), eventos_observados=last_end-first_end,
        envio_s=trial['send_seconds'], total_s=trial['total_seconds'],
        tasa_total=300/trial['total_seconds'], drenado_desde_pico_s=seconds,
        tasa_drenado=total(peak)/seconds, asignacion=trial['assignment']))

result = dict(casos=traces, lag=lag_report,
    filas={t: len(data[n][t]) for n, t in tables.values()},
    outbox_vacias=True, validos_fixture=9, invalidos_dlq=3,
    flujos_desde_react=8, control_c3=control_path.exists())
if control_path.exists():
    control = json.loads((AWS/'rds-control-y-categorias.json').read_text())
    for n,t in tables.values():
        row = control[n][t]
        assert row['esperados_control'] == row['presentes_control'] and not row['faltantes']
        assert control[n]['outbox']['pendientes'] == 0
    cat = control['catalogo']['categorias'][0]
    local = control['solicitudes']['categorias_locales'][0]
    assert cat['id'] == local['categoria_id'] and cat['nombre'] == local['nombre'] == 'Soporte EP3'
    result['filas_finales'] = {t: control[n][t]['total'] for n,t in tables.values()}
    result['categoria_replicada'] = local
(BASE / 'evidencias' / 'verificacion.json').write_text(json.dumps(result, ensure_ascii=False, indent=2), encoding='utf-8')
with (BASE / 'evidencias' / 'trazabilidad.csv').open('w', encoding='utf-8-sig', newline='') as f:
    names = ['escenario', 'eventId', 'key', 'topico', 'particion', 'offset', 'esperado', 'obtenido', 'tabla', 'fila_rds', 'archivo', 'numero', 'linea']
    writer = csv.DictWriter(f, fieldnames=names)
    writer.writeheader()
    for trace in traces:
        row = {n: trace.get(n, '') for n in names}
        row['tabla'] = trace['fila_rds']['tabla'] if trace['fila_rds'] else 'SIN ESCRITURA'
        row['fila_rds'] = json.dumps(trace['fila_rds'], ensure_ascii=False)
        writer.writerow(row)
print(json.dumps({k: v for k, v in result.items() if k not in ('casos', 'lag')}, ensure_ascii=False))
for trial in lag_report:
    print('c=', trial['concurrency'], 'pico=', trial['pico_total'],
          'total_s=', round(trial['total_s'], 2), 'eventos=', trial['eventos_observados'])
