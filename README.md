# OmniChannel Order Orchestrator

Sistema distribuído de alta escalabilidade para orquestração de pedidos e gerenciamento de transações em arquitetura orientada a microsserviços. Desenvolvido em Java 21, Spring Boot 3 e SQL Avançado, implementando padrões de resiliência corporativa como **Saga Pattern (Orchestration)** e **Transactional Outbox**.

## Arquitetura e Padrões Implementados

Em ambientes distribuídos, garantir consistência entre diferentes bases de dados sem comprometer a performance é um dos maiores desafios de engenharia. Este projeto demonstra soluções robustas para esses cenários:

### 1. Saga Pattern (Orquestração de Transações Distribuídas)
O fluxo de pedidos envolve múltiplos domínios independentes (Checkout, Pagamento, Estoque e Logística). O orquestrador gerencia a máquina de estados do pedido, assegurando que falhas em etapas críticas disparem transações de compensação (estornos e devoluções lógicas) para manter a integridade dos dados.

### 2. Transactional Outbox Pattern
Para evitar o problema de *dual-write* (falha ao publicar eventos em mensageiros após salvar no banco), os eventos de domínio são gravados na mesma transação ACID do pedido (`outbox_messages`). Um worker assíncrono consome essa tabela utilizando bloqueio otimizado (`FOR UPDATE SKIP LOCKED`), garantindo entrega garantida (*at-least-once delivery*).

### 3. Otimização e Concorrência de Banco de Dados
- **Optimistic Locking:** Proteção contra condições de corrida (*race conditions*) em atualizações simultâneas de status de pedidos através da anotação `@Version`.
- **Procedimentos Armazenados (PL/pgSQL):** Processamento em lote de eventos no outbox executado diretamente no SGBD para máxima eficiência de I/O.

## Tecnologias Utilizadas
- **Java 21** (Virtual Threads e recursos modernos da linguagem)
- **Spring Boot 3** (Data JPA, Transaction Management)
- **PostgreSQL / SQL Server** (JSONB, Procedures, Índices Parciais e de Cobertura)
- **Maven**

## Estrutura do Repositório
- `database/schema.sql`: Definição de tabelas relacionais, constraints de domínio e índices estratégicos.
- `database/procedures.sql`: Procedimentos para varredura de eventos pendentes no Outbox.
- `src/main/java/`: Código-fonte estruturado em camadas de modelo e orquestração de saga.

## Como Executar
1. Clone o repositório.
2. Configure a conexão com o banco de dados em `application.properties`.
3. Execute os scripts DDL localizados em `database/`.
4. Inicialize o projeto através do Maven:
   ```bash
   mvn spring-boot:run
   ```
