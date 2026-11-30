"""Empaqueta sólo JARs y scripts de despliegue, excluyendo credenciales y .env."""
from pathlib import Path
import hashlib
import tarfile

root = Path(__file__).resolve().parents[2]
destination = root / 'output' / 'ep3' / 'mesatech-ep3-deploy.tar.gz'
destination.parent.mkdir(parents=True, exist_ok=True)
jars = [root / 'bff/target/mesaTech-bff-0.0.1-SNAPSHOT.jar'] + [
    root / f'microservicios/{name}/target/mesatech-{name}-0.0.1-SNAPSHOT.jar'
    for name in ('catalogo','solicitudes')]
for path in jars:
    if not path.is_file():
        raise SystemExit(f'Primero compilar desde la raíz: falta {path.name}')
files = jars + [p for folder in ('infra','pruebas/ep3') for p in (root/folder).rglob('*')
                if p.is_file() and p.suffix in ('.sh','.py','.yaml','.json','.sql','.service')
                and '__pycache__' not in p.parts]
with tarfile.open(destination,'w:gz',compresslevel=1) as archive:
    for path in sorted(set(files)):
        archive.add(path,arcname=path.relative_to(root).as_posix(),recursive=False)
digest=hashlib.sha256(destination.read_bytes()).hexdigest()
destination.with_suffix(destination.suffix+'.sha256').write_text(digest+'  '+destination.name+'\n')
print(destination)
print(f'Archivos {len(set(files))} | bytes {destination.stat().st_size} | sha256 {digest}')
