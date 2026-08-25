# ChargeHub

Plataforma de gestão de uma rede de postos de carregamento de veículos elétricos, construída como referência de arquitetura de **microservices orientados a eventos**, com **PostgreSQL** (database-per-service), **Apache Kafka**, deploy em **Kubernetes** via **Helm**, e infraestrutura **AWS** provisionada com **Terraform**.

> Projeto pensado como complemento de backend ao [EV Navigator](.) — a app Android de navegação para postos de carregamento — mas totalmente autónomo e utilizável como demonstração de arquitetura de microservices em produção.

---

## 1. Arquitetura

```
                         ┌─────────────────┐
                Internet │   AWS ALB (Ingress)  │
                         └─────────┬────────┘
                                   │
                         ┌─────────▼────────┐
                         │    api-gateway    │  Spring Cloud Gateway
                         └─────────┬────────┘
              ┌───────────┬────────┼─────────┬──────────────┐
              ▼           ▼        ▼          ▼              
     ┌─────────────┐ ┌──────────┐ ┌──────────┐ ┌────────────────┐
     │station-service│ │booking-  │ │payment-  │ │notification-   │
     │              │ │service   │ │service   │ │service          │
     └──────┬───────┘ └────┬─────┘ └────┬─────┘ └───────┬────────┘
            │              │            │               │
      ┌─────▼────┐   ┌─────▼─────┐┌─────▼─────┐  ┌───────▼──────┐
      │station_db│   │booking_db ││payment_db ││notification_db│
      │(RDS PG)  │   │(RDS PG)   ││(RDS PG)   ││(RDS PG)        │
      └──────────┘   └───────────┘└───────────┘└────────────────┘

                    Apache Kafka (Amazon MSK)
       station-events ──▶ booking-events ──▶ payment-events
                              │                    │
                              └──────────┬─────────┘
                                         ▼
                              notification-service (consumidor)
```

### Serviços

| Serviço | Responsabilidade | Publica | Consome |
|---|---|---|---|
| `station-service` | CRUD de postos de carregamento e o seu estado | `station-events` | — |
| `booking-service` | Reservas; mantém réplica local (`station_view`) do estado dos postos | `booking-events` | `station-events` |
| `payment-service` | Processa (simula) o pagamento de cada reserva | `payment-events` | `booking-events` |
| `notification-service` | Envia notificações ao utilizador (log/e-mail) | — | `booking-events`, `payment-events` |
| `api-gateway` | Ponto de entrada único, roteamento HTTP | — | — |

### Porquê orientado a eventos?

O `booking-service` **não chama sincronamente** o `station-service` para saber se um posto está disponível. Em vez disso, mantém uma réplica local (`station_view`) atualizada por eventos Kafka — um padrão de *event-carried state transfer*. Isto significa que, se o `station-service` estiver temporariamente em baixo, as reservas continuam a poder ser validadas com a última informação conhecida, e os serviços podem escalar e ser desligados de forma independente.

Cada serviço tem a sua **própria base de dados** (database-per-service) — nenhum serviço acede diretamente à base de dados de outro.

---

## 2. Stack técnica

- **Java 21** + **Spring Boot 3.3** (Web, Data JPA, Validation, Actuator, Kafka)
- **PostgreSQL 16** com migrações geridas por **Flyway**
- **Apache Kafka** (local: modo KRaft via Docker; produção: **Amazon MSK** com autenticação IAM)
- **Docker** multi-stage builds (imagens finais `eclipse-temurin:21-jre-alpine`, non-root)
- **Kubernetes** + **Helm** (chart único, templates genéricos parametrizados por lista de serviços)
- **Terraform** para toda a infraestrutura AWS (VPC, EKS, RDS, MSK, ECR, IAM/IRSA)
- **GitHub Actions** para CI/CD com autenticação OIDC (sem chaves AWS estáticas)
- **External Secrets Operator** para sincronizar credenciais do AWS Secrets Manager para o cluster

---

## 3. Correr localmente

Pré-requisitos: Docker e Docker Compose.

```bash
docker compose up -d --build
```

Isto arranca: Kafka (KRaft), Kafdrop (UI para os tópicos, em `http://localhost:9000`), 4 instâncias PostgreSQL (uma por serviço) e os 5 microservices. O gateway fica acessível em `http://localhost:8080`.

### Fluxo de teste ponta a ponta

```bash
# 1. Criar um posto de carregamento
curl -X POST http://localhost:8080/api/stations \
  -H "Content-Type: application/json" \
  -d '{"name":"Posto Boavista","address":"Av. da Boavista, Porto","connectorType":"CCS","powerKw":50,"pricePerKwh":0.35}'
# guarda o "id" devolvido

# 2. Confirmar que o booking-service recebeu o evento e replicou o posto
curl http://localhost:8080/api/bookings   # (endpoint de reservas; a replica interna não é exposta por API)

# 3. Criar uma reserva para esse posto
curl -X POST http://localhost:8080/api/bookings \
  -H "Content-Type: application/json" \
  -d '{"stationId":"<id-do-posto>","userId":"joao123","startTime":"2026-08-11T10:00:00Z","endTime":"2026-08-11T11:00:00Z"}'

# 4. Verificar o pagamento gerado automaticamente
curl http://localhost:8080/api/payments

# 5. Verificar a notificação enviada
curl http://localhost:8080/api/notifications/user/joao123
```

Cada passo dispara o próximo via Kafka — podes acompanhar os eventos em tempo real no Kafdrop (`http://localhost:9000`).

### Correr um serviço individual fora do Docker

```bash
cd station-service
mvn spring-boot:run
# requer Postgres e Kafka locais (ex: só os containers de infraestrutura do compose)
docker compose up -d postgres-station kafka
```

### Testes

Cada serviço tem testes com **Testcontainers** (Postgres real em container) e **Kafka embebido**:

```bash
cd booking-service
mvn clean verify
```

---

## 4. Deploy em produção — passo a passo

### 4.1. Provisionar a infraestrutura AWS (Terraform)

```bash
cd terraform
terraform init
terraform plan -var="environment=production"
terraform apply -var="environment=production"
```

Isto cria: VPC com subnets públicas/privadas/BD em 3 AZs, cluster **EKS**, 5 repositórios **ECR**, 4 instâncias **RDS PostgreSQL** (uma por serviço, Multi-AZ em produção, credenciais geradas aleatoriamente e guardadas no **Secrets Manager**), cluster **MSK** com 3 brokers e autenticação IAM, e as roles IAM (incluindo **IRSA** para os pods acederem ao MSK/Secrets Manager sem credenciais estáticas).

```bash
terraform output configure_kubectl   # comando para ligar o kubectl ao novo cluster
```

### 4.2. Instalar dependências do cluster

```bash
# AWS Load Balancer Controller (para o Ingress tipo "alb")
helm install aws-load-balancer-controller eks/aws-load-balancer-controller \
  -n kube-system --set clusterName=chargehub-eks

# External Secrets Operator
helm install external-secrets external-secrets/external-secrets \
  -n external-secrets --create-namespace

kubectl apply -f k8s/external-secrets.yaml
```

### 4.3. Publicar as imagens

Normalmente feito pelo pipeline CI/CD (secção 5), mas manualmente:

```bash
aws ecr get-login-password --region eu-west-1 | \
  docker login --username AWS --password-stdin <ECR_REGISTRY>

for svc in station-service booking-service payment-service notification-service api-gateway; do
  docker build -t <ECR_REGISTRY>/chargehub/$svc:1.0.0 ./$svc
  docker push <ECR_REGISTRY>/chargehub/$svc:1.0.0
done
```

### 4.4. Preencher os valores de produção

Antes do primeiro deploy, editar `helm/chargehub/values.yaml` e `values-prod.yaml` com os valores reais gerados pelo Terraform:

```bash
terraform output ecr_repository_urls
terraform output msk_bootstrap_brokers_iam
terraform output rds_endpoints
```

Substituir: `global.imageRegistry`, `global.kafka.bootstrapServers`, `services[].db.host`.

### 4.5. Deploy com Helm

```bash
helm upgrade --install chargehub ./helm/chargehub \
  --namespace chargehub --create-namespace \
  -f ./helm/chargehub/values.yaml \
  -f ./helm/chargehub/values-prod.yaml \
  --set global.imageTag=1.0.0 \
  --atomic --wait --timeout 10m
```

`--atomic` garante rollback automático se o deploy falhar (ex: readiness probes não passam).

### 4.6. Verificar

```bash
kubectl get pods -n chargehub
kubectl get ingress -n chargehub    # endereço do Load Balancer
kubectl logs -f deployment/booking-service -n chargehub
```

---

## 5. CI/CD (GitHub Actions)

Pipeline em `.github/workflows/ci-cd.yaml`:

1. **Todos os pushes/PRs** → build e testes de cada serviço em paralelo (Testcontainers).
2. **Push em `develop`** → build das imagens, push para ECR, deploy automático em **staging**.
3. **Push em `main`** → build das imagens, push para ECR, deploy em **produção** — protegido por um [environment do GitHub](https://docs.github.com/en/actions/deployment/targeting-different-environments/using-environments-for-deployment) que exige aprovação manual.

Autenticação com a AWS via **OIDC** (`aws-actions/configure-aws-credentials`), sem chaves de acesso estáticas guardadas em secrets do GitHub.

---

## 6. Decisões de arquitetura relevantes

- **Database-per-service**: cada serviço só acede à sua própria base de dados; a integração entre serviços é feita exclusivamente por eventos Kafka ou (quando necessário) por chamadas REST através do gateway — nunca por acesso direto a bases de dados alheias.
- **Type mapping do Kafka**: os eventos são serializados/desserializados com `spring.json.type.mapping`, que usa um alias lógico (ex: `stationEvent`) em vez do nome completo da classe Java — desacopla os pacotes internos de cada serviço, que podem evoluir independentemente.
- **Autenticação IAM no MSK**: evita gerir passwords SASL; os pods autenticam-se usando a identidade IAM da sua Service Account (IRSA), a mesma usada para ler segredos do Secrets Manager.
- **Segredos fora do Helm**: as passwords das bases de dados nunca passam pelos values do Helm — são geridas pelo Terraform, guardadas no Secrets Manager, e sincronizadas para o cluster pelo External Secrets Operator.
- **Autoscaling**: HPA por serviço, baseado em CPU, com mínimos/máximos distintos consoante o padrão de carga esperado (ex: `booking-service` escala mais agressivamente que `notification-service`).
- **Imagens imutáveis em produção**: `values-prod.yaml` usa sempre uma tag semântica (nunca `latest`), e o ECR está configurado com `IMAGE_TAG_MUTABILITY=IMMUTABLE`.

---

## 7. Estrutura do repositório

```
chargehub/
├── station-service/         # Java 21 + Spring Boot — CRUD de postos
├── booking-service/         # Reservas + réplica local do estado dos postos
├── payment-service/         # Processamento (simulado) de pagamentos
├── notification-service/    # Notificações
├── api-gateway/             # Spring Cloud Gateway
├── docker-compose.yml       # Ambiente de desenvolvimento local
├── helm/chargehub/          # Chart Helm único para todos os serviços
├── terraform/                # VPC, EKS, RDS, MSK, ECR, IAM/IRSA
├── k8s/                      # Manifests avulsos (ex: External Secrets)
└── .github/workflows/        # Pipeline CI/CD
```

---

## 8. Possíveis extensões

- Substituir o processamento simulado do `payment-service` por integração real (Stripe, Adyen).
- Adicionar `station-service` → geolocalização com PostGIS para pesquisa "postos perto de mim" (liga-se naturalmente ao EV Navigator).
- Observabilidade completa: Prometheus + Grafana + tracing distribuído (OpenTelemetry) entre os 5 serviços.
- Testes de contrato (Spring Cloud Contract) entre produtores e consumidores de eventos Kafka.
