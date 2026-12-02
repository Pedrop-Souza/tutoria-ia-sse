# Sistema de Tutoria Assíncrono com IA

Sistema distribuído de perguntas e respostas: o React envia a pergunta, o Gateway publica no RabbitMQ,
o Worker consulta uma LLM via Spring AI (Groq na nuvem, ou Ollama local) e a resposta volta ao React via **SSE**.

```
React ──POST /perguntas (JWT)──► Gateway ──► perguntas.exchange ──► perguntas.queue ──► Worker
  ▲                                                                                      │
  │                                                                          Spring AI (Groq/Ollama)
  │                                                                                      │
  └──SSE /respostas/stream (JWT)── Gateway ◄── respostas.queue ◄── respostas.exchange ◄──┘
                                 (@RabbitListener + SseEmitter)
```

## Projetos

| Pasta          | O que é                                                                        | Porta |
|----------------|--------------------------------------------------------------------------------|-------|
| `back/gateway` | Spring Boot (Web + Security/JWT com jjwt + AMQP). Recebe perguntas e envia respostas via SSE | 8080  |
| `back/worker`  | Spring Boot **sem servidor web**. Consome perguntas, chama a LLM, publica respostas | -     |
| `front`        | React + Vite + TypeScript (React Router, TanStack Query, Zustand, Tailwind, React Hook Form + Zod) | 5173  |
| `docker-compose.yml` | MySQL (3307), RabbitMQ (5674, painel em 15674) e Ollama (11434) com o modelo `llama3.2` (opcional, ver abaixo) |       |

## Como rodar

Pré-requisitos: Docker, JDK 21+ e Node 20+.

```bash
# 1. MySQL + RabbitMQ + Ollama (na primeira vez baixa o modelo llama3.2, ~2 GB)
docker compose up -d

# 2. Gateway (na primeira vez, crie o arquivo back/gateway/.env com a chave do JWT,
#    com pelo menos 32 caracteres. Ex: CHAVE_SECRETA=uma-chave-secreta-com-32-caracteres-ou-mais)
cd back/gateway
./mvnw spring-boot:run

# 3. Worker (outro terminal; pode subir mais de um). Antes, obtenha a chave do Groq e crie
#    o arquivo back/worker/.env (veja a seção "Chave da API do Groq" abaixo).
cd back/worker
./mvnw spring-boot:run

# 4. Front-end (outro terminal)
cd front
npm install
npm run dev
```

Acesse http://localhost:5173 e entre com `aluno1@mail.com` / `123` (ou `aluno2@mail.com` / `123`).

## Chave da API do Groq

O Worker usa o Groq (API de LLM na nuvem) por padrão. Sem a chave, as perguntas falham com erro de
autenticação. Para obtê-la e configurá-la:

1. Crie uma conta em https://console.groq.com e gere uma chave em https://console.groq.com/keys.
   A chave começa com `gsk_` e só é mostrada uma vez, então copie na hora.
2. Crie o arquivo `back/worker/.env` com a linha abaixo, substituindo pelo valor da sua chave:

   ```
   GROQ_API_KEY=gsk_sua_chave_aqui
   ```

3. Não coloque a chave em `application.properties` nem no código, e não a envie para o git. O arquivo
   `.env` já está no `.gitignore` do Worker.
4. Se rodar o Worker pela IDE (IntelliJ), o `.env` não é lido automaticamente. Adicione
   `GROQ_API_KEY=<sua chave>` em **Environment variables** da configuração de execução.

Para usar o Ollama local no lugar do Groq (sem chave), troque `spring.ai.model.chat=openai` por
`spring.ai.model.chat=ollama` em `back/worker/src/main/resources/application.properties`. Isso exige o
container `ollama` do `docker-compose.yml` em execução.

## Detalhes da implementação

- **JWT**: `POST /autenticacao/login` (com `{email, senha}`) devolve `{token, idUsuario, nome, role}`. O token
  é gerado pelo `JwtService` (biblioteca jjwt, HS256, válido por 2 horas) com o id do usuário no `subject`.
  As demais rotas exigem `Authorization: Bearer <token>`, validado pelo `JwtAuthenticationFilter`. A chave
  fica na variável `CHAVE_SECRETA` do arquivo `back/gateway/.env` (fora do git).
- **SSE**: o React abre `GET /respostas/stream` com `@microsoft/fetch-event-source` (que permite enviar o header
  com o token). O Gateway guarda um `SseEmitter` por id de usuário num `ConcurrentHashMap`, e o `RespostaListener`
  envia cada resposta apenas para o emitter do usuário dono da pergunta.
- **correlationId**: gerado pelo Gateway em cada pergunta e devolvido pelo Worker na resposta, para o React
  saber qual pergunta foi respondida.
- **Filas duráveis**: `perguntas.queue` e `respostas.queue` são declaradas como duráveis nos dois projetos, e
  as mensagens são publicadas como persistentes (padrão do `RabbitTemplate`).
- **Routing key do usuário**: `respostas.exchange` é uma exchange do tipo *topic*. O Worker publica cada resposta
  com a routing key `respostas.<idUsuario>` (ex: `respostas.1`) e a `respostas.queue` está ligada a ela com `respostas.*`.
- **Um worker por pergunta**: o Worker usa `prefetch=1`, então o RabbitMQ entrega cada pergunta ao primeiro worker
  disponível (dá para subir vários workers ao mesmo tempo).
- **Serialização**: `JacksonJsonMessageConverter` nos dois lados.
- **LLM**: o Worker tem os dois starters do Spring AI (OpenAI e Ollama), e `spring.ai.model.chat` no
  `application.properties` escolhe qual é usado. O padrão é `openai`, apontando para o Groq (modelos open source
  na nuvem, com API compatível com a da OpenAI; a chave fica na variável `GROQ_API_KEY` do arquivo
  `back/worker/.env`, fora do git). Trocando para `ollama`, o Worker usa o Ollama do `docker-compose.yml`, sem chave.
- **Retry**: o `TutorService` do Worker tenta chamar a LLM até 3 vezes, esperando 2 segundos entre as
  tentativas. Se todas falharem, publica uma resposta com `erro: true`.
- **Usuários**: ficam na tabela `usuario` do MySQL (banco `tutoria`, usuário `root`/`root`, porta 3307).
  A tabela é recriada a cada start (`ddl-auto=create`) e o `GatewayApplication` insere `aluno1@mail.com` e
  `aluno2@mail.com` com a senha `123` (hash BCrypt). O `UsuarioDetailsService` busca o usuário no banco
  durante o login.

Para testar a API sem o front, use `back/gateway/src/main/resources/testes.http`.
