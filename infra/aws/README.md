# AWS Academy deployment

Estos scripts asumen que la terminal usa las credenciales temporales activas del laboratorio. Nunca copies `AWS_ACCESS_KEY_ID`, `AWS_SECRET_ACCESS_KEY` o `AWS_SESSION_TOKEN` al repositorio.

## Serverless

```bash
export AWS_REGION=us-east-1
export STACK_NAME=salescloud-ep3
./infra/aws/provision-serverless.sh
aws cloudformation describe-stacks --stack-name "$STACK_NAME" --query 'Stacks[0].Outputs'
```

Si SAM no está disponible en el laboratorio, ejecuta `sam deploy` desde tu computador con las credenciales temporales mientras estén vigentes.

## ECR

```bash
aws ecr create-repository --repository-name salescloud-sales-service
aws ecr get-login-password --region "$AWS_REGION" | docker login --username AWS --password-stdin "$ECR_REGISTRY"
```

Repite el repositorio para cada servicio y publica las imágenes generadas por el pipeline.

## Swarm en EC2

1. Instala Docker en las instancias permitidas por el laboratorio.
2. En el manager ejecuta `ADVERTISE_ADDR=<ip-privada> ./infra/swarm/init-manager.sh`.
3. Ejecuta `docker swarm join-token worker` en el manager.
4. En cada worker usa el token con `SWARM_MANAGER_ADDR=<ip-manager> SWARM_JOIN_TOKEN=<token> ./infra/swarm/join-worker.sh`.
5. Crea el secreto con `DB_PASSWORD=<valor> STACK_ENV_FILE=<archivo> ./infra/swarm/deploy.sh`.
6. Demuestra escala con `docker service scale salescloud_sales-service=3` y verifica `docker service ls`.
