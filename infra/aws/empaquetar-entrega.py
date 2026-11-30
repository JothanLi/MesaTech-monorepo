"""Respaldo portable de las fuentes versionadas y evidencias de ambos repositorios."""
import hashlib
import json
from pathlib import Path
import subprocess
import zipfile

ROOT=Path(__file__).resolve().parents[2]
FRONTEND=ROOT.parent/'MesaTechFrontend'
OUTPUT=ROOT/'output'/'ep3'
OUTPUT.mkdir(parents=True,exist_ok=True)
destination=OUTPUT/'MesaTech_EP3_entrega.zip'
commits={}
with zipfile.ZipFile(destination,'w',zipfile.ZIP_DEFLATED) as archive:
    for name,repo in [('backend',ROOT),('frontend',FRONTEND)]:
        commits[name]=subprocess.check_output(['git','-C',str(repo),'rev-parse','HEAD'],text=True).strip()
        paths=subprocess.check_output(['git','-C',str(repo),'ls-files','-z']).decode('utf-8').split('\0')
        for relative in filter(None,paths):
            path=Path(relative)
            if path.name.startswith('.env') and path.name!='.env.example':
                continue
            if path.suffix.lower() in ('.pem','.key') or any(p in ('.git','node_modules','target') for p in path.parts):
                continue
            source=repo/path
            if source.is_file():
                archive.write(source,name+'/'+path.as_posix())
    archive.writestr('commits.json',json.dumps(commits,indent=2))
digest=hashlib.sha256(destination.read_bytes()).hexdigest()
destination.with_suffix('.zip.sha256').write_text(digest+'  '+destination.name+'\n',encoding='utf-8')
print(destination)
print('SHA256',digest)
