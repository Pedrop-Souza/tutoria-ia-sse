# Sistema de Tutoria Assíncrono com IA

Sistema distribuído de perguntas e respostas: o React envia a pergunta, o Gateway publica no RabbitMQ,
o Worker consulta uma LLM (Ollama via Spring AI) e a resposta volta ao React via **SSE**.

```
React ──POST /perguntas (JWT)──► Gateway ──► perguntas.exchange ──► perguntas.queue ──► Worker
  ▲                                                                                      │
  │                                                                                Spring AI (Ollama)
  │                                                                                      │
  └──SSE /respostas/stream (JWT)── Gateway ◄── respostas.queue ◄── respostas.exchange ◄──┘
                                 (@RabbitListener + SseEmitter)
```

## Projetos

| Pasta          | O que é                                                                        | Porta |
|----------------|--------------------------------------------------------------------------------|-------|
| `back/gateway` | Spring Boot (Web + Security/JWT + AMQP). Recebe perguntas e envia respostas via SSE | 8080  |
| `back/worker`  | Spring Boot **sem servidor web**. Consome perguntas, chama a LLM, publica respostas | -     |
| `front`        | React + Vite + TypeScript                                                      | 5173  |
| `docker-compose.yml` | MySQL (3307), RabbitMQ (5672, painel em 15672) e Ollama (11434) com o modelo `llama3.2` |       |

## Como rodar

Pré-requisitos: Docker, JDK 21+ e Node 20+.

```bash
# 1. MySQL + RabbitMQ + Ollama (na primeira vez baixa o modelo llama3.2, ~2 GB)
docker compose up -d

# 2. Gateway
cd back/gateway
./mvnw spring-boot:run

# 3. Worker (outro terminal; pode subir mais de um)
cd back/worker
./mvnw spring-boot:run

# 4. Front-end (outro terminal)
cd front
npm install
npm run dev
```

Acesse http://localhost:5173 e entre com `aluno1` / `123` (ou `aluno2` / `123`).

## Detalhes da implementação

- **JWT**: `POST /auth/login` devolve um token HS256 (válido por 1 hora). As demais rotas exigem
  `Authorization: Bearer <token>`, validado pelo filtro padrão do Spring Security (`oauth2-resource-server`).
- **SSE**: o React abre `GET /respostas/stream` com `@microsoft/fetch-event-source` (que permite enviar o header
  com o token). O Gateway guarda um `SseEmitter` por usuário num `ConcurrentHashMap`, e o `RespostaListener`
  envia cada resposta apenas para o emitter do usuário dono da pergunta.
- **correlationId**: gerado pelo Gateway em cada pergunta e devolvido pelo Worker na resposta, para o React
  saber qual pergunta foi respondida.
- **Filas duráveis**: `perguntas.queue` e `respostas.queue` são declaradas como duráveis nos dois projetos, e
  as mensagens são publicadas como persistentes (padrão do `RabbitTemplate`).
- **Serialização**: `JacksonJsonMessageConverter` nos dois lados.
- **Retry**: o `TutorService` do Worker tenta chamar a LLM até 3 vezes, esperando 2 segundos entre as
  tentativas. Se todas falharem, publica uma resposta com `erro: true`.
- **Usuários**: ficam na tabela `usuario` do MySQL (banco `tutoria`, usuário `root`/`root`, porta 3307).
  A tabela é recriada a cada start (`ddl-auto=create`) e o `GatewayApplication` insere `aluno1` e `aluno2`
  com a senha `123` (sem criptografia). O `UsuarioService` busca o usuário no banco durante o login.

Para testar a API sem o front, use `back/gateway/src/main/resources/testes.http`.
