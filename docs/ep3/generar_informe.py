"""Regenera el informe y su versión HTML a partir del registro de evidencias."""
from pathlib import Path
import html
import json
from reportlab.lib import colors
from reportlab.lib.pagesizes import letter
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.platypus import SimpleDocTemplate, Paragraph, Spacer, Table, TableStyle, Image, PageBreak
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont

BASE = Path(__file__).resolve().parent
data = json.loads((BASE / 'registro.json').read_text(encoding='utf-8'))
verification_path = BASE/'evidencias'/'verificacion.json'
verification = json.loads(verification_path.read_text(encoding='utf-8')) if verification_path.exists() else None
for name, file in [('Arial', 'arial.ttf'), ('Arial-Bold', 'arialbd.ttf')]:
    pdfmetrics.registerFont(TTFont(name, str(Path('C:/Windows/Fonts') / file)))
styles = getSampleStyleSheet()
for name in ['Normal', 'BodyText']:
    styles[name].fontName='Arial'; styles[name].fontSize=10.5; styles[name].leading=15
    styles[name].spaceAfter=8
for name in ['Title','Heading1','Heading2']:
    styles[name].fontName='Arial-Bold'; styles[name].textColor=colors.black
styles['Title'].fontSize=23; styles['Title'].leading=28
styles['Heading1'].fontSize=17; styles['Heading1'].leading=21
styles['Heading2'].fontSize=12; styles['Heading2'].leading=16
styles.add(ParagraphStyle('Small',parent=styles['BodyText'],fontSize=9,leading=12))
story=[]
def p(text, style='BodyText'):
    story.append(Paragraph(html.escape(text),styles[style]))
def heading(text): p(text,'Heading1')
def table(headers, rows, widths):
    cells=[[Paragraph(html.escape(str(c)),styles['Small']) for c in row] for row in [headers,*rows]]
    t=Table(cells,colWidths=widths,repeatRows=1,hAlign='LEFT')
    t.setStyle(TableStyle([
        ('BACKGROUND',(0,0),(-1,0),colors.HexColor('#E3EAF2')),
        ('GRID',(0,0),(-1,-1),0.5,colors.HexColor('#D9D9D9')),
        ('VALIGN',(0,0),(-1,-1),'MIDDLE'),
        ('LEFTPADDING',(0,0),(-1,-1),8),('RIGHTPADDING',(0,0),(-1,-1),8),
        ('TOPPADDING',(0,0),(-1,-1),7),('BOTTOMPADDING',(0,0),(-1,-1),7)
    ]))
    story.append(t); story.append(Spacer(1,12))

p('Proceso de implementación de EP3','Title')
p('MesaTech Cloud','Heading2')
p('Registro actualizado al '+data['actualizado'],'Small')
if data.get('commits'):
    p('Código backend evaluado: '+data['commits']['backend'],'Small')
    p('Código React evaluado: '+data['commits']['frontend'],'Small')
p(data['resumen'])
heading('Infraestructura del laboratorio')
p('Región '+data['region']+'. VPC '+data['vpc']+'. Los recursos ajenos al proyecto se conservan sin modificaciones.')
table(['Componente','Identificador','Estado observado'],data['recursos'],[105,215,184])
p('Las capturas siguientes corresponden a observaciones reales de la consola. Cada una indica qué demuestra y qué falta por verificar. Las capturas de estados iniciales se conservan para documentar la reconstrucción.','Small')
p('Se aplicaron las siete reglas internas y se restringió SSH al origen temporal de CloudShell. Cada EC2 se conectó a su propia RDS con certificado verificado y cifrado TLS_AES_256_GCM_SHA384. Las contraseñas maestras permanecen administradas por AWS.','Small')

for shot in data['capturas']:
    story.append(PageBreak())
    heading(shot['id']+' '+shot['titulo'])
    p(shot['observado'])
    image_path=BASE/shot['archivo']
    img=Image(str(image_path)); img.drawHeight=img.imageHeight*504/img.imageWidth; img.drawWidth=504
    story.append(img); story.append(Spacer(1,12))
    p('Procedimiento','Heading2'); p(shot['pasos'])
    p('Alcance de la evidencia','Heading2'); p(shot['limite'])
    p('Archivo original '+shot['archivo'],'Small')

story.append(PageBreak())
heading('Implementación y validación local')
p('El repositorio incorpora los tres tópicos de negocio, la DLQ, consumidores con validación previa, confirmación manual, reintentos acotados y persistencia idempotente por eventId. Las operaciones de dominio guardan los eventos en una outbox transaccional antes de su publicación.')
table(['Módulo','Pruebas ejecutadas','Fallos y errores'],[
    ['Eventos','5','0'],['BFF','7','0'],['Solicitudes','11','0'],['Catálogo','9','0'],['Total','32','0']], [180,162,162])
p('El comando Maven package terminó con BUILD SUCCESS. Las pruebas nuevas usan H2 y simulan el envío Kafka; no sustituyen las pruebas contra los brokers y las bases RDS reales.')
p('React también compiló correctamente en modo de producción con CI=true. Pasaron siete pruebas. Se recuperó la consulta del detalle v2 al abrir una solicitud, con su versión de API, indicador de cierre y mensaje si la consulta falla.')
p('Procedimiento reproducible','Heading2')
for text in [
    '1. Configurar los grupos de seguridad y crear dos RDS MySQL independientes sin acceso público.',
    '2. Instalar Docker en el broker y levantar infra/brokers/compose.yaml. Configurar RabbitMQ y crear los cuatro tópicos de tres particiones.',
    '3. Compilar desde la raíz con mvnw.cmd clean package. Instalar Java 17 y desplegar los tres JAR con infra/instalar-servicio.sh.',
    '4. Completar las variables por servicio, mantener el tenant de Entra ID y conectar API Gateway al BFF. Actualizar la URL de API del frontend.',
    '5. Ejecutar la aceptación y registrar manifiestos, filas RDS, logs y capturas. Consultar docs/EP3.md para los comandos y contratos completos.'
]: p(text)

story.append(PageBreak())
heading('Evidencias para la aceptación')
table(['Escenario','Evidencia requerida','Estado'],data['aceptacion'],[103,260,141])
p('Trazabilidad de cada caso','Heading2')
p('Registrar la entrada, el resultado esperado, el resultado obtenido y su evidencia. Para Kafka cruzar eventId, key, tópico, partición, offset, decisión del servicio, fila RDS y línea exacta de operacion.log. No completar resultados hasta ejecutar la prueba.')
p('Medición de lag','Heading2')
p('Guardar las salidas de kafka-consumer-groups con CURRENT-OFFSET, LOG-END-OFFSET y LAG en los momentos basal, pico y recuperado. Repetir el mismo volumen de 300 eventos con concurrencia 1 y 3, usando UUID nuevos y comenzando con lag cero. Documentar asignaciones, duración y tasa de drenado.')
p('Paquete de entrega','Heading2')
p('Incluir el commit evaluado, los seis JSON, la topología de tópicos y grupos, las instrucciones reproducibles, los logs reales y el informe con versiones, EC2, propietarios de RDS y evidencias. El archivo registro.json permite incorporar nuevas capturas y regenerar este informe.')
p('Fuentes','Heading2')
p('Guía PDF aportada por el usuario, páginas 1 a 7; código y reportes Maven del monorepo; consola AWS del laboratorio observada el 30 de noviembre de 2026. La guía es una orientación de implementación; no se ha recibido una pauta oficial adicional.','Small')

if data.get('versiones'):
    story.append(PageBreak())
    heading('Inventario de versiones y publicación')
    table(['Componente','Versión o configuración'],data['versiones'],[150,354])
    p('API HTTPS: https://dv6tqzx3t7.execute-api.us-east-1.amazonaws.com. Integración mediante VPC link v30gob y ALB interno. El BFF sólo admite conexiones desde el SG del ALB; ambos servicios de dominio usan direcciones privadas.','Small')
    p('Los usuarios RabbitMQ de aplicación tienen permisos separados de publicación y consumo. La gestión 15672 permanece bloqueada desde Internet. RDS mantiene acceso público No y secretos administrados por AWS.','Small')

if verification:
    decisions = ['ATENCION_PREFERENTE','ATENCION_NORMAL','EN_SEGUIMIENTO',
                 'SALIO_DE_ATENCION','CORRECCION_FORMATO','REQUIERE_REVISION']
    selected = [next(c for c in verification['casos']
                     if c['escenario']=='react_dominio' and c['esperado']==d) for d in decisions]
    for index, case in enumerate(selected):
        if index % 2 == 0:
            story.append(PageBreak())
            heading('Flujos completos: React → dominio → Kafka → RDS')
        p('K'+str(index+1)+' '+case['esperado'],'Heading2')
        p('eventId: '+case['eventId'],'Small')
        row=case['fila_rds']
        fields={k:v for k,v in row.items() if k in ('prioridad','estado_anterior','estado_nuevo','nombre_anterior','nombre_nuevo')}
        table(['Dato','Resultado observado'],[
            ['Entrada',json.dumps(fields,ensure_ascii=False)],
            ['Tópico / key',case['topico']+' / '+case['key']],
            ['Partición / offset',case['particion']+' / '+case['offset']],
            ['Esperado / obtenido',case['esperado']+' / '+row['decision']],
            ['Fila RDS',row['base']+'.'+row['tabla']+'; PK event_id='+case['eventId']],
        ],[116,388])
        p('Línea exacta del consumidor ('+case['archivo']+':'+str(case['numero'])+')','Small')
        p(case['linea'],'Small')
        p('El registro PUBLICADO de la outbox usa el mismo eventId, tópico, key, partición y offset. Los registros originales y las ocho operaciones de dominio están en evidencias/trazabilidad.csv.','Small')
    cases=[c for c in verification['casos'] if c['escenario']=='validacion']
    for start in range(0,len(cases),2):
        story.append(PageBreak())
        heading('Validación: inválido y válido con la misma key')
        pair=cases[start:start+2]
        p(pair[0]['topico'],'Heading2')
        p('La key '+pair[0]['key']+' conserva la partición '+pair[0]['particion']+'. El inválido se deriva a DLQ sin escritura RDS; el válido siguiente se guarda y avanza un offset.')
        for case in pair:
            p(case['obtenido']+' — '+case['eventId'],'Heading2')
            p('Entrada: '+json.dumps(case['entrada'],ensure_ascii=False),'Small')
            p('Esperado y obtenido: '+case['esperado']+'. Offset '+case['offset']+'. '+('Fila RDS '+case['fila_rds']['tabla'] if case['fila_rds'] else 'Sin fila RDS; UUID presente en dlq.txt.'),'Small')
            p(case['archivo']+':'+str(case['numero'])+' — '+case['linea'],'Small')
    story.append(PageBreak())
    heading('Incidente de lag y comparación controlada')
    p('Se aplicó KAFKA_DELAY_MS=500 sólo al consumidor de solicitudes.creadas. Cada ejecución controlada recibió 300 altas distribuidas por entidad y diez eventos de cada uno de los otros dos tópicos. Se comenzó con lag cero y se esperó la asignación estable de los consumidores.')
    table(['Concurrencia','Eventos','Pico observado','Total s','Eventos/s'],[
        [x['concurrency'],x['eventos_observados'],x['pico_total'],f"{x['total_s']:.2f}",f"{x['tasa_total']:.2f}"] for x in verification['lag']], [88,65,112,100,139])
    p('Total: desde el inicio del envío automatizado hasta la primera observación de lag cero. La tasa es 300/total e incluye el arranque de las tres herramientas de publicación y el intervalo de muestreo; no es un benchmark de capacidad máxima.','Small')
    table(['Concurrencia','Pico → lag cero (s)','Pendientes/s desde pico'],[
        [x['concurrency'],f"{x['drenado_desde_pico_s']:.2f}",f"{x['tasa_drenado']:.2f}"] for x in verification['lag']], [112,196,196])
    p('Se confirmó en RDS la presencia de los 300 UUID de la ejecución aislada, más diez eventos en cada flujo restante. La categoría Soporte EP3 se replicó con el mismo ID entre las dos bases. El estado final contiene 905 filas de atención, 37 de historial y 35 de auditoría; ambas outbox están vacías.')
    p('Archivos para reproducir el análisis','Heading2')
    p('evidencias/aws/mesatech-lag-resultados.json conserva c1 y el primer c3. evidencias/aws/mesatech-lag-c3-control.json conserva el c3 aislado. Los manifiestos lote-c1.jsonl y lote-control-c3.jsonl contienen los UUID y entradas comparables. verificar_evidencias.py cruza las filas, logs y mediciones sin conectar a AWS.','Small')
    story.append(PageBreak())
    heading('Offsets por partición: basal, pico y recuperado')
    table(['Concurrencia','Fase','Partición','CURRENT','LOG-END','LAG'],[
        [x['concurrency'],phase,r['partition'],r['current'] if r['current'] is not None else '-',r['end'],r['lag']]
        for x in verification['lag'] for phase,key in [('Basal','basal'),('Pico','pico'),('Recuperado','recuperado')]
        for r in x[key]['rows'] if r['group']=='mesatech-solicitudes-atencion'
    ],[80,90,80,84,85,85])
    p('Cuando Kafka muestra CURRENT y LAG como guion por ausencia del primer commit, se conserva el dato original y se calcula el pendiente como LOG-END menos el offset inicial 0. Los tópicos eran nuevos y no hubo expiración de mensajes. Se conservan todas las salidas originales en los JSON.','Small')
    p('La primera ejecución de concurrencia 3 coincidió con dos altas desde React y se conserva como preliminar; la comparación utiliza su repetición aislada. Con un consumidor, éste recibe las tres particiones. Con tres consumidores, cada uno recibe una partición. Al finalizar se restauró KAFKA_DELAY_MS=0 y se mantuvo KAFKA_CONCURRENCY=3.','Small')

def footer(canvas,doc):
    canvas.setFont('Arial',8); canvas.setFillColor(colors.HexColor('#555555'))
    canvas.drawString(54,30,'MesaTech Cloud  |  EP3  |  '+data['region'])
    canvas.drawRightString(558,30,str(doc.page))
SimpleDocTemplate(str(BASE/'Informe_EP3.pdf'),pagesize=letter,leftMargin=54,rightMargin=54,
    topMargin=48,bottomMargin=48,title='Proceso de implementación de EP3',author='MesaTech').build(story,onFirstPage=footer,onLaterPages=footer)

def html_table(headers,rows):
    return '<table><thead><tr>'+''.join('<th>'+html.escape(x)+'</th>' for x in headers)+'</tr></thead><tbody>'+''.join('<tr>'+''.join('<td>'+html.escape(str(c))+'</td>' for c in row)+'</tr>' for row in rows)+'</tbody></table>'
sections=['<h1>Proceso de implementación de EP3</h1><p>MesaTech Cloud · '+html.escape(data['actualizado'])+'</p>',
    '<p>'+html.escape(data['resumen'])+'</p>',
    '<h2>Inventario verificado</h2>',html_table(['Componente','Identificador','Estado'],data['recursos'])]
for shot in data['capturas']:
    sections += ['<section><h2>'+html.escape(shot['id']+' '+shot['titulo'])+'</h2>',
        '<p>'+html.escape(shot['observado'])+'</p>',
        '<img src="'+shot['archivo']+'" alt="'+html.escape(shot['titulo'])+'">',
        '<p><strong>Procedimiento</strong> '+html.escape(shot['pasos'])+'</p>',
        '<p><strong>Alcance</strong> '+html.escape(shot['limite'])+'</p></section>']
sections += ['<h2>Pruebas locales</h2><p>Maven package correcto, 32 pruebas y cero fallos. Persistencia H2 y envíos Kafka simulados. React compiló en producción con CI=true y pasó siete pruebas, incluida la consulta v2 recuperada.</p>',
    '<h2>Matriz de aceptación</h2>',html_table(['Escenario','Evidencia','Estado'],data['aceptacion']),
    '<p>El procedimiento completo y los comandos se mantienen en <a href="../EP3.md">EP3.md</a>. Cada nueva evidencia se incorpora a registro.json.</p>']
if verification:
    sections += ['<h2>Resultados verificables</h2><p><a href="evidencias/trazabilidad.csv">Trazabilidad completa (CSV)</a> · <a href="evidencias/verificacion.json">Verificación y mediciones (JSON)</a></p>',
        html_table(['Concurrencia','Eventos','Pico','Segundos','Eventos/s'],[[str(x['concurrency']),str(x['eventos_observados']),str(x['pico_total']),f"{x['total_s']:.2f}",f"{x['tasa_total']:.2f}"] for x in verification['lag']])]
(BASE/'informe.html').write_text('<!doctype html><html lang="es"><meta charset="utf-8"><title>Proceso de implementación de EP3</title><style>body{font:16px/1.6 system-ui,sans-serif;max-width:1100px;margin:48px auto;padding:0 24px;color:#18212b}h1,h2{color:#000}table{border-collapse:collapse;width:100%;margin:20px 0}td,th{border:1px solid #d9d9d9;padding:12px;text-align:left}th{background:#e3eaf2}img{width:100%;height:auto;border:1px solid #ddd}section{margin:48px 0}@media print{section{break-before:page}body{margin:0}}</style>'+''.join(sections)+'</html>',encoding='utf-8')
print(BASE/'Informe_EP3.pdf')
print(BASE/'informe.html')
