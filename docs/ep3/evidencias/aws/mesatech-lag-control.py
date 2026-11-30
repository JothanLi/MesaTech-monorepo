import json,time,shlex,pathlib,datetime
from mesatech_ops import run,SOL,BROKER
ROOT='/home/ubuntu/mesatech-ep3'
COMPOSE='sudo docker compose -f '+ROOT+'/infra/brokers/compose.yaml exec -T kafka /opt/kafka/bin/'
GROUP='mesatech-solicitudes-atencion'
def ssh(i,cmd,data=None):
 r=run(i,cmd,data)
 if r.returncode: raise RuntimeError('Comando remoto fallido '+str(r.returncode)+' '+r.stderr.decode()[-300:])
 return r.stdout.decode()
def configure(c,delay):
 code="import pathlib; p=pathlib.Path('/etc/mesatech/solicitudes.env'); lines=[x for x in p.read_text().splitlines() if not x.startswith(('KAFKA_CONCURRENCY=','KAFKA_DELAY_MS='))]; p.write_text(chr(10).join(lines+['KAFKA_CONCURRENCY="+str(c)+"','KAFKA_DELAY_MS="+str(delay)+"'])+chr(10))"
 ssh(SOL,'sudo python3 -c '+shlex.quote(code)+' && sudo systemctl restart mesatech@solicitudes')
def snapshot():
 raw=ssh(BROKER,COMPOSE+'kafka-consumer-groups.sh --bootstrap-server kafka:19092 --describe --all-groups')
 rows=[]
 for line in raw.splitlines():
  f=line.split()
  if len(f)>=7 and f[2].isdigit() and f[5].isdigit(): rows.append(dict(group=f[0],topic=f[1],partition=int(f[2]),current=int(f[3]),end=int(f[4]),lag=int(f[5]),consumer=f[6]))
 return dict(utc=datetime.datetime.now(datetime.timezone.utc).isoformat(),monotonic=time.monotonic(),rows=rows,raw=raw)
def lag(s): return sum(r['lag'] for r in s['rows'] if r['group']==GROUP)
def save(out): pathlib.Path('/tmp/mesatech-lag-c3-control.json').write_text(json.dumps(out,indent=2))
out=[]
try:
 for c in (3,):
  print('CONFIGURANDO concurrencia='+str(c),flush=True); configure(c,500)
  for attempt in range(30):
   time.sleep(4); basal=snapshot(); members={r['consumer'] for r in basal['rows'] if r['group']==GROUP and r['consumer']!='-'}
   if len(members)==c and lag(basal)==0: break
  else: raise RuntimeError('Grupo no estabilizado')
  assignment=ssh(BROKER,COMPOSE+'kafka-consumer-groups.sh --bootstrap-server kafka:19092 --describe --group '+GROUP+' --members --verbose')
  item=dict(concurrency=c,delay_ms=500,basal=basal,assignment=assignment,samples=[]); out.append(item); save(out)
  print('BASAL c='+str(c)+' lag='+str(lag(basal))+' miembros='+str(len(members)),flush=True)
  start=time.monotonic()
  ssh(BROKER,'cd '+ROOT+' && sudo python3 pruebas/ep3/enviar.py lote --cantidad 300 > evidencias/lote-control-c'+str(c)+'.jsonl')
  item['send_seconds']=time.monotonic()-start
  for attempt in range(90):
   sample=snapshot(); item['samples'].append(sample); save(out)
   print('MUESTRA c='+str(c)+' lag='+str(lag(sample))+' utc='+sample['utc'],flush=True)
   if lag(sample)==0: break
   time.sleep(3)
  else: raise RuntimeError('No recupero lag cero')
  item['total_seconds']=time.monotonic()-start
  item['events_per_second']=300/item['total_seconds']; save(out)
  print('RECUPERADO c='+str(c)+' segundos='+str(round(item['total_seconds'],2))+' tasa='+str(round(item['events_per_second'],2)),flush=True)
finally:
 configure(3,0)
 print('RETARDO_RESTAURADO_A_CERO',flush=True)
