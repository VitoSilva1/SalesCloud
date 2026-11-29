# Serverless SalesCloud

Esta carpeta implementa el flujo de la EP3:

```text
POST /sales/events -> API Gateway -> PublishSaleFunction -> SalesQueue -> ProcessSaleFunction
```

## Despliegue con AWS SAM

```bash
sam validate --template-file template.yaml
sam build --template-file template.yaml
sam deploy --guided --template-file .aws-sam/build/template.yaml
```

Durante `--guided`, usa la región y el stack permitidos por AWS Academy. No guardes las credenciales temporales en el repositorio.

## Prueba

```bash
curl -X POST "$PUBLISH_SALE_API" \
  -H 'content-type: application/json' \
  -d '{"saleId":42,"customerId":7,"total":12990}'
```

Luego verifica la invocación de `ProcessSaleFunction` en CloudWatch Logs y la cola de mensajes fallidos si envías un evento inválido.
