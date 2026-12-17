# Treino Partner Deals (Kotlin + Spring Boot)

Projeto prático de evolução arquitetural inspirado no ecossistema Wellhub (`mini-bff` -> `mini-deals` -> PostgreSQL + S3), com foco em boas práticas de backend, testes, eventos assíncronos e Kubernetes local (OrbStack).

## Arquitetura Atual
- **`mini-deals`**: API em Kotlin + Spring Boot (Java 21) organizada em camadas (`DealsController`, `DealsService`, `S3Service`), com controlo de concorrência otimista (`version`), registo em `audit_log` e publicação/consumo assíncrono de eventos (`PartnerConditionUpdatedEvent` -> `SalesforceSyncConsumer`).
- **`mini-bff`**: camada BFF em evolução para orquestração de serviços.
- **PostgreSQL & S3**: persistência de condições comerciais e auditoria, além de geração de links temporários para contratos.
- **Kubernetes (OrbStack)**: `Deployment` (`2 replicas`) e `Service` (`mini-deals-service`) declarados em `k8s-mini-deals.yaml`.

## Como Correr Testes
Na pasta `mini-deals`:

```bash
./gradlew test