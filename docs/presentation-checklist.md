# Guion de presentación EP3 (3-8 minutos)

1. Mostrar la arquitectura: API Gateway, Eureka, microservicios, PostgreSQL, SQS y Lambda.
2. Ejecutar `docker compose up --build` y demostrar endpoints locales.
3. Mostrar `docker stack services salescloud` y `docker node ls`.
4. Ejecutar `docker service scale salescloud_sales-service=3` y verificar réplicas.
5. Mostrar el workflow de GitHub Actions con build, test, push y despliegue.
6. Mostrar la cola SQS y explicar el evento `SALE_CREATED`.
7. Ejecutar un POST al endpoint de API Gateway y mostrar el log de Lambda consumidora.
8. Explicar API Gateway, seguridad, DLQ y reintentos de SQS.
9. Cerrar con el flujo completo y los criterios de escalabilidad, disponibilidad y mantenibilidad.

La narración debe ser realizada por los estudiantes, con audio claro y sin ruido de fondo.
