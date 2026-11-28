# SalesCloud EP3 AWS Academy - Diseño

## Intención

Completar la mayor parte técnica de la Evaluación Parcial 3 sin depender de una cuenta AWS concreta. El repositorio debe quedar preparado para construir imágenes, desplegar microservicios con Docker Swarm, automatizar CI/CD y conectar una cola SQS con una función Lambda mediante API Gateway.

## Objetivos

- Mantener el flujo local existente de Spring Boot, Eureka, PostgreSQL y gateway.
- Crear imágenes reproducibles y aptas para publicarse en Amazon ECR.
- Añadir una definición de Docker Swarm con réplicas, healthchecks y red overlay.
- Añadir pipeline CI/CD reutilizable, parametrizado por secretos y variables del laboratorio.
- Añadir infraestructura AWS opcional y de bajo acoplamiento para SQS, Lambda y API Gateway.
- Publicar un evento de venta a SQS y procesarlo con Lambda.
- Proteger el gateway con autenticación JWT básica sin romper el desarrollo local.
- Documentar exactamente qué comandos ejecuta el estudiante dentro de AWS Academy.

## Fuera de alcance

- Crear o modificar recursos reales en AWS.
- Guardar credenciales, claves privadas o secretos en el repositorio.
- Garantizar que todos los servicios del laboratorio estén habilitados.
- Reemplazar el video, la narración o la entrega en AVA.

## Enfoques considerados

1. **Solo scripts manuales AWS CLI**: menor inversión inicial, pero poca trazabilidad y más trabajo repetitivo para la presentación.
2. **Terraform completo para toda la plataforma**: máxima automatización, pero puede exceder permisos, cuotas y tiempo de un laboratorio temporal.
3. **Diseño híbrido parametrizable (elegido)**: Terraform/CloudFormation mínimo para componentes serverless, scripts AWS CLI para las operaciones que suelen estar restringidas y Docker Swarm desacoplado de la cuenta. Permite adaptar nombres, región, VPC, IP y permisos del laboratorio sin reescribir el proyecto.

## Arquitectura propuesta

Cliente -> API Gateway -> Lambda de publicación -> SQS -> Lambda consumidora.

El backend Spring continúa detrás de un gateway propio y puede ser desplegado en Docker Swarm sobre EC2. El flujo de venta publica un evento asíncrono; Lambda lo consume y deja trazabilidad en CloudWatch. Los secretos y nombres de recursos se inyectan por variables de entorno.

## Decisiones técnicas

- AWS será el proveedor objetivo porque el estudiante dispone de AWS Academy.
- Python 3.12 será el runtime de Lambda por simplicidad y disponibilidad.
- SQS Standard será la cola por costo y disponibilidad en laboratorios.
- La integración cloud se mantendrá separada del dominio Spring para que el backend siga funcionando localmente.
- La seguridad local usará un perfil permisivo documentado; la nube exigirá API key/JWT o autorización configurable según permisos del laboratorio.

## Pendientes que requieren al estudiante

- Confirmar región y servicios permitidos por AWS Academy.
- Crear/usar credenciales temporales del laboratorio.
- Elegir EC2 existente o crear instancias para Swarm.
- Ejecutar despliegues, registrar evidencias y grabar el video con las voces de los estudiantes.
