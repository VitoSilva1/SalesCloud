# SalesCloud AWS Academy EP3 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Preparar SalesCloud para la EP3 con imágenes Docker seguras, Docker Swarm, CI/CD, SQS, Lambda, API Gateway y documentación ejecutable en AWS Academy.

**Architecture:** Se conserva el backend Spring actual. Las imágenes se publican en ECR y se despliegan en Swarm sobre EC2 mediante un stack separado del Compose local. La integración asíncrona usa SQS y dos funciones Lambda: una publicadora detrás de API Gateway y otra consumidora con trigger SQS. Los nombres, región, URLs y secretos son variables de entorno.

**Tech Stack:** Java 21, Spring Boot 4, Maven, Docker, Docker Swarm, GitHub Actions, AWS CLI, Python 3.12 Lambda, SQS, API Gateway, CloudWatch y Terraform opcional.

**Spec:** `docs/superpowers/specs/2026-11-28-aws-academy-ep3-design.md`

## Global Constraints

- No incluir credenciales AWS en el repositorio.
- Mantener `docker compose up --build` funcional para desarrollo local.
- No desplegar ni modificar recursos reales de AWS desde este trabajo.
- Todas las imágenes cloud deben usar nombres configurables por variables.
- El flujo de venta debe tolerar que SQS no esté configurado en modo local.
- La documentación debe distinguir comandos locales de comandos AWS Academy.

## Review Focus

- La definición Swarm no puede depender de `build` ni de `depends_on.condition`.
- El productor de eventos debe fallar de forma explícita y segura cuando falte la configuración SQS.
- Lambda debe validar JSON y no perder mensajes en errores permanentes.
- El pipeline no debe ejecutar despliegues si faltan secretos.
- El gateway no debe exponer secretos ni dejar una falsa promesa de autenticación.

---

### Task 1: Contrato de evento y productor SQS en sales-service

**Files:**
- Create: `sales-service/src/main/java/com/example/sales_service/messaging/SaleEvent.java`
- Create: `sales-service/src/main/java/com/example/sales_service/messaging/SaleEventPublisher.java`
- Modify: `sales-service/src/main/java/com/example/sales_service/service/SaleService.java`
- Modify: `sales-service/src/main/resources/application.yaml`
- Test: `sales-service/src/test/java/com/example/sales_service/messaging/SaleEventPublisherTest.java`

**Interfaces:**
- Produces event JSON with `eventType`, `saleId`, `customerId`, `total` and `occurredAt`.
- Publishes only when `AWS_SQS_QUEUE_URL` is configured; otherwise logs a local-mode skip.

- [ ] Write a failing test for event serialization and disabled-local behavior.
- [ ] Run the focused test and verify failure because the messaging types do not exist.
- [ ] Implement the event and publisher using AWS SDK v2 SQS, injected configuration and explicit error logging.
- [ ] Call the publisher after a successful sale persistence.
- [ ] Run the focused test and then all sales-service tests.

### Task 2: Lambda producer/consumer and serverless deployment assets

**Files:**
- Create: `serverless/publish-sale/app.py`
- Create: `serverless/process-sale/app.py`
- Create: `serverless/requirements.txt`
- Create: `serverless/template.yaml`
- Create: `serverless/events/sqs.json`
- Create: `serverless/README.md`
- Test: `serverless/tests/test_handlers.py`

**Interfaces:**
- `publish-sale` accepts `{ "saleId": ..., "customerId": ..., "total": ... }` and sends it to SQS.
- `process-sale` consumes SQS batches and returns batch item failures for retry semantics.

- [ ] Write failing handler tests for valid input, invalid input and partial batch failure.
- [ ] Run tests and verify failure because handlers do not exist.
- [ ] Implement handlers with environment validation, JSON validation and structured logging.
- [ ] Add SAM template for queue, DLQ, Lambda roles, API Gateway and SQS event source mapping.
- [ ] Run Python tests and SAM template validation if available.

### Task 3: Docker image hardening and Swarm stack

**Files:**
- Create: `.dockerignore`
- Create: `docker-stack.yml`
- Create: `infra/swarm/init-manager.sh`
- Create: `infra/swarm/join-worker.sh`
- Create: `infra/swarm/deploy.sh`
- Modify: `*/Dockerfile`
- Modify: `README.md`

- [ ] Add Dockerfile checks that assert every service uses a runtime image, non-root user and fixed application path.
- [ ] Run the checks and verify the current Dockerfiles fail the hardening assertions.
- [ ] Convert Dockerfiles to reproducible multi-stage builds with a non-root runtime and healthcheck-compatible images.
- [ ] Add a Swarm stack using prebuilt ECR image variables, overlay network, replicas and update/restart policies.
- [ ] Add safe scripts that print required variables and never echo credentials.
- [ ] Validate Compose and stack YAML syntax.

### Task 4: CI/CD and AWS provisioning scripts

**Files:**
- Create: `.github/workflows/ci-cd.yml`
- Create: `infra/aws/provision-serverless.sh`
- Create: `infra/aws/deploy-swarm.sh`
- Create: `infra/aws/README.md`
- Modify: `README.md`

- [ ] Add a static test that checks the workflow has build, test, image push and deployment gates.
- [ ] Run the test and verify failure because the workflow is absent.
- [ ] Implement a GitHub Actions workflow with pull-request validation and guarded main-branch deployment.
- [ ] Implement AWS CLI scripts using required-variable checks and region parameters.
- [ ] Document the AWS Academy credential setup without storing keys.
- [ ] Validate YAML and shell syntax.

### Task 5: Gateway security and presentation evidence

**Files:**
- Create: `api-gateway/src/main/java/com/example/api_gateway/config/ApiSecurityProperties.java`
- Modify: `api-gateway/src/main/java/com/example/api_gateway/config/SecurityConfig.java`
- Create: `docs/ep3-runbook.md`
- Modify: `docs/presentation-checklist.md`
- Modify: `README.md`
- Test: `api-gateway/src/test/java/com/example/api_gateway/config/SecurityConfigTest.java`

- [ ] Write a failing security test for actuator/public route behavior and protected backend mode.
- [ ] Run the test and verify failure because protected mode is not configurable.
- [ ] Implement a profile/configuration switch so local mode stays demonstrable and cloud mode can require bearer tokens/API Gateway authorization.
- [ ] Document the full evidence sequence for IE1, IE4, IE5, IE7, IE10 and IE11-IE15.
- [ ] Run the complete Maven test suite and final static validations.

### Task 6: Final verification and gap report

**Files:**
- Modify: `docs/ep3-runbook.md`
- Create: `docs/ep3-status.md`

- [ ] Run every available local test, YAML validation, shell syntax check and Python test.
- [ ] Record what is verified locally and what remains AWS Academy-only.
- [ ] Recheck Git status for accidental secrets or generated artifacts.
- [ ] Produce the final handoff with exact commands for the student.
