# ServiceHub API

API backend em **Spring Boot 3** + **Java 17** para o checkpoint do projeto ServiceHub: cadastro e gestão de serviços.

## Requisitos do checkpoint

- Spring Web, Spring Data JPA, PostgreSQL, SpringDoc OpenAPI
- CRUD completo do recurso **Serviço**
- Swagger UI em `/swagger-ui.html`
- Camadas Controller → Service → Repository
- Status HTTP: `201`, `200`, `204`, `400`, `404`

## Como rodar

1. Suba o Postgres:

```bash
docker compose up -d
```

2. Rode a aplicação (na pasta do projeto):

```bash
mvn spring-boot:run
```

3. Abra a documentação:

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

## Endpoints

| Método | Caminho | Status de sucesso |
|--------|---------|-------------------|
| POST | `/api/servicos` | 201 |
| GET | `/api/servicos` | 200 |
| GET | `/api/servicos/{id}` | 200 |
| PUT | `/api/servicos/{id}` | 200 |
| PATCH | `/api/servicos/{id}` | 200 |
| DELETE | `/api/servicos/{id}` | 204 |

Exemplo de payload:

```json
{
  "nome": "Encanamento residencial",
  "descricao": "Desentupimento de pias e ralos, visita técnica inclusa",
  "preco": 150.00,
  "duracaoMinutos": 60,
  "ativo": true
}
```

## Estrutura

```
src/main/java/com/servicehub/api/
  api/                 # controllers e DTOs
  config/              # OpenAPI
  domain/servico/      # entidade, repository e service
  exception/           # 400 / 404
```
