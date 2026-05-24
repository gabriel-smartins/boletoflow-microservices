# BoletoFlow — Microserviço de Processamento de Boletos

Aplicação backend composta por dois microserviços Java Spring Boot para processamento assíncrono de solicitações de pagamento por boleto usando Kafka + Avro. O fluxo cobre: recebimento HTTP da solicitação, persistência local (H2), publicação de mensagem Avro em tópico Kafka, consumo por um worker validador que executa regras de negócio, persistência do resultado e publicação de notificações.

**Principais problemas que resolve:** automação do fluxo de pagamento por boleto com mensageria resiliente e validação assíncrona, separando recepção (API) e processamento (worker) para escalabilidade.

**Monorepo:** contém os módulos `boletoflow` (API/producer) e `validator-boletoflow` (consumer/processor).

**Links úteis:**

- Schema Avro: [boletoflow/src/main/avro/boleto.avsc](boletoflow/src/main/avro/boleto.avsc#L1-L12)
- API controller (exposição REST): [boletoflow/src/main/java/com/github/gabrielsmartins/boletoflow/controller/BoletoController.java](boletoflow/src/main/java/com/github/gabrielsmartins/boletoflow/controller/BoletoController.java#L1-L40)
- Config Kafka/serializers: [boletoflow/src/main/java/com/github/gabrielsmartins/boletoflow/config/KafkaConfig.java](boletoflow/src/main/java/com/github/gabrielsmartins/boletoflow/config/KafkaConfig.java#L1-L120)
- Consumer do validador: [validator-boletoflow/src/main/java/com/github/gabrielsmartins/validator_boletoflow/service/kafka/BoletoConsumer.java](validator-boletoflow/src/main/java/com/github/gabrielsmartins/validator_boletoflow/service/kafka/BoletoConsumer.java#L1-L80)
- Docker Compose (Kafka + Schema Registry): [docker-compose.yaml](docker-compose.yaml#L1-L80)

**Tecnologias e padrões**

- **Linguagens / Frameworks:** Java 21, Spring Boot 3.x, Spring Kafka, Avro
- **Build / Execução:** Maven (`mvn` / `./mvnw`)
- **Mensageria:** Apache Kafka + Confluent Schema Registry (Avro)
- **Banco:** H2 (in-memory, usado para desenvolvimento)
- **Documentação API:** Springdoc / OpenAPI (Swagger UI)
- **Padrões e decisões de arquitetura:** separação API/worker, mensagens Avro para contratos fortemente tipados, uso de chaves de mensagem para particionamento, manual acknowledge para controle de processamento e idempotência local.

**Arquitetura e decisões de design**

- O sistema é composto por dois serviços independentes:
  - `boletoflow` — endpoint HTTP para receber solicitações e publicar mensagens Avro no tópico `solicitacao-boleto`.
  - `validator-boletoflow` — consumidor Kafka que valida, persiste status e publica notificações no tópico `notificacao-boleto`.
- Mensageria e contrato:
  - Mensagens seguem o schema Avro em [boletoflow/src/main/avro/boleto.avsc](boletoflow/src/main/avro/boleto.avsc#L1-L12). O `avro-maven-plugin` gera classes Java durante `generate-resources`.
  - Produtor usa `KafkaAvroSerializer` apontando para o Schema Registry (configurado via `spring.kafka.properties.schema.registry.url`).
- Concorrência, partições e ordenação:
  - O produtor define uma chave baseada no primeiro caractere do `codigoBarras` (`BoletoProducer.getKey`) para direcionar mensagens a partições específicas, preservando ordenação por chave.
  - O consumidor no validador usa `ack-mode: MANUAL_IMMEDIATE` (ver [validator-boletoflow/src/main/resources/application.yaml](validator-boletoflow/src/main/resources/application.yaml#L1-L80)) para controlar confirmações apenas após processamento bem-sucedido, evitando perda/dupla execução.
- Resiliência e idempotência:
  - Persistência local em H2 facilita desenvolvimento; em produção recomenda-se migrar para RDBMS ou datastore com suporte a escrita idempotente.
  - O validador valida e persiste estados (`VALIDADO`, `ERRO_VALIDACAO`, `PAGO`, `ERRO_PAGAMENTO`), reduzindo efeitos de re-entrega.

```mermaid
flowchart LR
  Client[Cliente HTTP]
  subgraph API
    A[boletoflow - REST API \n(port 8282)]
  end
  subgraph KafkaStack
    K[Kafka (tópico solicitacao-boleto)]
    SR[Schema Registry]
    KN[Kafka (tópico notificacao-boleto)]
  end
  subgraph Worker
    V[validator-boletoflow \n(consumer, port 8383)]
  end

  Client -- POST /api/v1/boleto --> A
  A -- publica Avro --> K
  K -- entrega --> V
  V -- publica resultado --> KN
  V -- persiste status --> DB[(H2 DB)]
  style SR fill:#f9f,stroke:#333,stroke-width:1px
```

**Pré-requisitos (local)**

- `Java 21` (JDK 21)
- `Maven 3.8+` (ou usar `./mvnw` presente nos módulos)
- `Docker` e `Docker Compose` (para rodar Kafka + Schema Registry localmente)

**Rodando local (passo a passo)**

1. Iniciar a stack Kafka/Schema Registry (executar na raiz):

```bash
docker compose up -d
```

2. Rodar o serviço `boletoflow` (API + producer):

```bash
# na raiz do projeto
./boletoflow/mvnw -f boletoflow spring-boot:run
```

3. Rodar o serviço `validator-boletoflow` (consumer/processor):

```bash
./validator-boletoflow/mvnw -f validator-boletoflow spring-boot:run
```

Observações:

- As configurações padrão esperam `KAFKA_EXTERNAL_PORT=9092` e `SCHEMA_REGISTRY_PORT=8081` (podem ser sobrescritas via variáveis de ambiente). Veja [docker-compose.yaml](docker-compose.yaml#L1-L80).
- Para empacotar e executar como JAR:

```bash
# Build
./mvnw -T 1C -DskipTests package

# Executar JAR do módulo boletoflow
java -jar boletoflow/target/boletoflow-0.0.1-SNAPSHOT.jar

# Executar JAR do módulo validator-boletoflow
java -jar validator-boletoflow/target/validator-boletoflow-0.0.1-SNAPSHOT.jar
```

**Endpoints principais (exemplos)**

- `POST /api/v1/boleto` — cria solicitação de pagamento e publica mensagem Avro
  - Request JSON:

```json
{
  "codigoBarras": "23793381286000000000000000000000000000000000"
}
```

- Resposta: `201 Created` com `BoletoDTO` contendo `codigoBarras`, `statusBoleto`, `dataCriacao`, `dataAtualizacao`.

- `GET /api/v1/boleto/{codigoBarras}` — consulta status do boleto
  - Resposta: `200 OK` com `BoletoDTO` ou `404` se não existir.

Swagger UI (documentação interativa):

- `boletoflow` — http://localhost:8282/swagger-ui.html
- `validator-boletoflow` — http://localhost:8383/swagger-ui.html

H2 Console (desenvolvimento):

- `boletoflow` H2 console: http://localhost:8282/h2-console
- `validator-boletoflow` H2 console: http://localhost:8383/h2-console

**Tópicos Kafka utilizados**

- `solicitacao-boleto` — produtor: `boletoflow`, consumidor: `validator-boletoflow`
- `notificacao-boleto` — produtor: `validator-boletoflow` (após validação/pagamento)

**Observações técnicas relevantes (para portfólio)**

- Uso de Avro + Schema Registry promove evolução de contrato entre produtores/consumidores.
- Particionamento por chave aplicada para balancear carga e preservar ordenação por chave.
- Controle manual de ack (`MANUAL_IMMEDIATE`) evita confirmar mensagens antes do processamento completo.
- O projeto usa `avro-maven-plugin` para gerar classes a partir de schemas (ver [boletoflow/pom.xml](boletoflow/pom.xml#L1-L120)).

**Como contribuir / testar localmente**

- Rodar `docker compose up -d` para a infraestrutura de mensageria.
- Executar os módulos com `./mvnw -f <module> spring-boot:run`.
- Testes: executar `./mvnw -f <module> test` nos módulos.

---

Se quiser, eu posso:

- adicionar exemplos de `dockerfile`/`docker-compose` para empacotar os microsserviços, ou
- criar scripts de integração simples para demonstrar envio/consumo de mensagens (curl + kafka-console-consumer).
