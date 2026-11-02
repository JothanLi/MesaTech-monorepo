"""Ejecutar EN EC2 C: python3 configurar.py. Solicita secretos sin mostrarlos."""
import base64
import getpass
import json
import urllib.request

admin = input('Usuario administrador: ').strip()
password = getpass.getpass('Password administrador: ')
auth = base64.b64encode(f'{admin}:{password}'.encode()).decode()

def request(method, path, data):
    req = urllib.request.Request('http://127.0.0.1:15672/api/' + path,
        data=json.dumps(data).encode(), method=method,
        headers={'Authorization': 'Basic ' + auth, 'Content-Type': 'application/json'})
    with urllib.request.urlopen(req, timeout=15) as response:
        response.read()

request('PUT', 'vhosts/mesatech', {})
for user, write, read in (
    ('catalogo_pub', r'^catalogo\.exchange$', r'^$'),
    ('solicitudes_cons', r'^$', r'^solicitudes\.catalogo\.queue$')):
    secret = getpass.getpass(f'Password para {user}: ')
    if len(secret) < 16:
        raise SystemExit('Utilice passwords de al menos 16 caracteres.')
    request('PUT', 'users/' + user, {'password': secret, 'tags': ''})
    request('PUT', 'permissions/mesatech/' + user,
            {'configure': '^$', 'write': write, 'read': read})
request('PUT', 'exchanges/mesatech/catalogo.exchange',
        {'type': 'direct', 'durable': True, 'auto_delete': False, 'internal': False, 'arguments': {}})
request('PUT', 'queues/mesatech/solicitudes.catalogo.queue',
        {'durable': True, 'auto_delete': False, 'arguments': {'x-queue-type': 'classic'}})
request('POST', 'bindings/mesatech/e/catalogo.exchange/q/solicitudes.catalogo.queue',
        {'routing_key': 'categoria.creada', 'arguments': {}})
print('Virtual host, usuarios sin privilegios administrativos y topologia configurados.')
