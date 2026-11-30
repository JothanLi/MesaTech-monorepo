import boto3,json,shlex,pathlib
from mesatech_ops import run,CAT,SOL,BROKER
rds=boto3.client('rds',region_name='us-east-1'); sm=boto3.client('secretsmanager',region_name='us-east-1')
code="""import json,sys,ssl,pymysql,datetime
c=json.load(sys.stdin)
db=pymysql.connect(host=c['host'],user=c['username'],password=c['password'],database=c['database'],ssl=ssl.create_default_context(cafile='/tmp/mesatech-rds-ca.pem'),cursorclass=pymysql.cursors.DictCursor)
result={}
with db.cursor() as q:
 for t in c['tables']:
  q.execute('SELECT * FROM '+t)
  result[t]=q.fetchall()
print(json.dumps(result,default=str))
db.close()
"""
out={}
for n,inst,tables in [('catalogo',CAT,['prioridad_auditoria','evento_outbox']),('solicitudes',SOL,['solicitud_atencion','solicitud_historial_estado','evento_outbox'])]:
 d=rds.describe_db_instances(DBInstanceIdentifier='mesatech-ep3-'+n)['DBInstances'][0]
 s=json.loads(sm.get_secret_value(SecretId=d['MasterUserSecret']['SecretArn'])['SecretString'])
 s.update(host=d['Endpoint']['Address'],database='mesatech_'+n,tables=tables)
 r=run(inst,'python3 -c '+shlex.quote(code),json.dumps(s).encode())
 if r.returncode: raise RuntimeError(n+' consulta fallida')
 out[n]=json.loads(r.stdout)
 for table,rows in out[n].items():
  print(n,table,'filas='+str(len(rows)))
  for row in rows: print(row.get('event_id'),row.get('entidad_id'),row.get('decision'))
r=run(BROKER,'cat /home/ubuntu/mesatech-ep3/evidencias/reglas.jsonl /home/ubuntu/mesatech-ep3/evidencias/validacion.jsonl')
out['manifiesto']=[json.loads(x) for x in r.stdout.decode().splitlines()]
pathlib.Path('/tmp/mesatech-rds-resultados.json').write_text(json.dumps(out,indent=2))
print('RESULTADOS_GUARDADOS /tmp/mesatech-rds-resultados.json')
