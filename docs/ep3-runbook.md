# EP3 Runbook - SalesCloud

## 1. Validación local

```bash
for service in service-registry auth-service product-service sales-service api-gateway; do
  (cd "$service" && ./mvnw clean test package)
done
python3 -m unittest discover -s serverless/tests -v
docker compose config --quiet
AUTH_DB_URL=jdbc:postgresql://db/auth \
PRODUCT_DB_URL=jdbc:postgresql://db/product \
SALES_DB_URL=jdbc:postgresql://db/sales \
  docker compose -f docker-stack.yml config --quiet
```

## 2. Publicación de imágenes

```bash
export AWS_REGION=us-east-1
export ECR_REGISTRY=<cuenta>.dkr.ecr.$AWS_REGION.amazonaws.com
export IMAGE_TAG=$(git rev-parse --short HEAD)
aws ecr get-login-password --region "$AWS_REGION" | docker login --username AWS --password-stdin "$ECR_REGISTRY"
for service in service-registry auth-service product-service sales-service api-gateway; do
  docker build -t "$ECR_REGISTRY/salescloud-$service:$IMAGE_TAG" "$service"
  docker push "$ECR_REGISTRY/salescloud-$service:$IMAGE_TAG"
done
```

## 3. Serverless

```bash
export STACK_NAME=salescloud-ep3
./infra/aws/provision-serverless.sh
aws cloudformation describe-stacks --stack-name "$STACK_NAME" --query 'Stacks[0].Outputs'
```

Guarda el output de `PublishSaleApi` y úsalo para probar el productor:

```bash
curl -X POST "$PUBLISH_SALE_API" -H 'content-type: application/json' \
  -d '{"saleId":42,"customerId":7,"total":12990}'
```

## 4. Swarm

En el manager:

```bash
ADVERTISE_ADDR=<ip-privada-manager> ./infra/swarm/init-manager.sh
docker swarm join-token worker
```

En cada worker:

```bash
SWARM_MANAGER_ADDR=<ip-manager> \
SWARM_JOIN_TOKEN=<token> \
  ./infra/swarm/join-worker.sh
```

En el manager, crea un archivo de variables fuera de Git con `AUTH_DB_URL`, `PRODUCT_DB_URL`, `SALES_DB_URL`, `ECR_REGISTRY`, `IMAGE_TAG`, `AWS_REGION` y `AWS_SQS_QUEUE_URL`. Luego:

```bash
export DB_PASSWORD='<secreto temporal>'
export STACK_ENV_FILE=/opt/salescloud/stack.env
./infra/swarm/deploy.sh
docker node ls
docker stack services salescloud
docker service scale salescloud_sales-service=3
docker service ps salescloud_sales-service
```

## 5. Evidencia para el video

1. `docker images` y `docker compose up --build` local.
2. Endpoints `/products`, `/auth` y `/sales` desde Postman.
3. `docker stack services salescloud` y `docker node ls`.
4. `docker service scale` de 2 a 3 réplicas.
5. Commit/push y ejecución del pipeline.
6. URL de API Gateway y mensaje visible en SQS/CloudWatch.
7. Flujo completo desde POST externo hasta logs de `ProcessSaleFunction`.
