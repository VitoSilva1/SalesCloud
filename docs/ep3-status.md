# Estado EP3

## Implementado en el repositorio

- Dockerfiles multi-stage para los cinco servicios, usuario no root y runtime Java 21.
- `.dockerignore`.
- `docker-stack.yml` con réplicas, políticas de actualización, red overlay y secreto de base de datos.
- Scripts de manager, worker y despliegue Swarm.
- Productor SQS opcional en `sales-service`.
- Lambda publicadora vía API Gateway y Lambda consumidora vía SQS.
- DLQ y reintentos mediante AWS SAM.
- Workflow CI/CD con validación, build, publicación ECR y despliegue serverless condicionado.
- Seguridad configurable del gateway mediante `GATEWAY_PROTECTED`.
- Runbook y checklist del video.

## Requiere ejecución del estudiante

- Crear o usar los recursos AWS Academy y comprobar permisos.
- Elegir región, VPC, subredes, instancias EC2 y base de datos.
- Crear repositorios ECR si el laboratorio no permite que el pipeline los cree.
- Ejecutar `sam deploy` y guardar los outputs.
- Inicializar el clúster Swarm y abrir puertos entre nodos.
- Configurar variables y secretos de GitHub sin copiar credenciales al repo.
- Ejecutar pruebas de extremo a extremo en AWS.
- Grabar el video con las voces de la pareja y subirlo a AVA.

## Limitaciones conocidas

- AWS Academy puede bloquear IAM, CloudFormation, SAM, SSM, ECR o API Gateway; en ese caso se deben usar los recursos precreados por el laboratorio.
- El flujo Spring publica a SQS solo cuando `AWS_SQS_QUEUE_URL` está configurada; en local se registra un salto controlado.
- La protección del gateway local es permisiva por defecto; en cloud debe activarse `GATEWAY_PROTECTED=true` o delegarse autorización en API Gateway.
