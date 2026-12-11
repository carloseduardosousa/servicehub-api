# ServiceHub API

API do Mapa de Construção: cadastro, login, publicação de serviço, contratação, andamento e avaliação.

Spring Boot 3, Java 17, PostgreSQL, JWT e erros em `application/problem+json`.

## Subir

Na pasta do projeto, com o Docker Desktop aberto:

```bash
docker compose up -d --build
```

A API responde em http://localhost:8090/api/v1/info .

O CORS já libera `http://localhost:5173`, que é a origem da bancada.

## Contrato usado pela bancada

| Método | Caminho | Quem |
|--------|---------|------|
| GET | `/api/v1/info` | público |
| POST | `/api/v1/auth/register` | público |
| POST | `/api/v1/auth/login` | público |
| POST | `/api/v1/services` | prestador |
| POST | `/api/v1/service-requests` | cliente |
| PATCH | `/api/v1/service-requests/{id}/status` | prestador do serviço |
| POST | `/api/v1/service-requests/{id}/reviews` | cliente da ordem concluída |
| GET | `/api/v1/services/{id}/reviews` | público |

Sem token, criar serviço responde 401. Cliente publicando serviço responde 403. Ordem concluída voltando para `PENDING` responde 409. Os três erros usam ProblemDetail.

## Entrega

O repositório precisa estar público (ou com o professor `eduwinner` como colaborador) e a versão final marcada com a tag `etapa-final`.
