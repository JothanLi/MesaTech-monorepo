import boto3,subprocess
EC2=boto3.client('ec2',region_name='us-east-1'); EIC=boto3.client('ec2-instance-connect',region_name='us-east-1')
KEY='/tmp/mesatech-ep3-ssh'
CAT='i-06e574c437acc5df1'; SOL='i-0f0fbfd20b3f8380a'; BROKER='i-0b33074e6c12bc95a'
def run(ident,cmd,data=None):
    i=EC2.describe_instances(InstanceIds=[ident])['Reservations'][0]['Instances'][0]
    EIC.send_ssh_public_key(InstanceId=ident,InstanceOSUser='ubuntu',AvailabilityZone=i['Placement']['AvailabilityZone'],SSHPublicKey=open(KEY+'.pub').read())
    return subprocess.run(['ssh','-o','BatchMode=yes','-i',KEY,'-o','StrictHostKeyChecking=yes','-o','ConnectTimeout=15','ubuntu@'+i['PublicIpAddress'],cmd],input=data,stdin=subprocess.DEVNULL if data is None else None,capture_output=True)
if __name__=='__main__':
    for ident in [CAT,SOL,BROKER]:
        packages='docker.io docker-compose-v2 python3-pymysql' if ident==BROKER else 'openjdk-17-jre-headless python3-pymysql'
        script='#!/bin/bash\nset -e\nexport DEBIAN_FRONTEND=noninteractive\napt-get update -qq\napt-get install -y -qq '+packages+'\necho BOOTSTRAP_OK\n'
        r=run(ident,'cat > /tmp/mesatech-bootstrap.sh; sudo chmod 700 /tmp/mesatech-bootstrap.sh; sudo nohup /tmp/mesatech-bootstrap.sh > /tmp/mesatech-bootstrap.log 2>&1 < /dev/null &',script.encode())
        print(ident,'bootstrap_enviado',r.returncode,r.stderr.decode()[-300:],flush=True)
