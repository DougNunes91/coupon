# Coupon Management API

API REST para gerenciamento de cupons de desconto.

## Tecnologias

- Java 17
- Spring Boot 3.2.0
- H2
- Maven

## Como Rodar

### 1. Rodar a aplicação
```bash
mvn spring-boot:run
```

### 2. Acessar
- **API:** http://localhost:8080
- **Swagger:** http://localhost:8080/swagger-ui.html

## Endpoints

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/coupon` | Criar cupom |
| GET | `/coupon/{id}` | Buscar por ID |
| GET | `/coupon/code/{code}` | Buscar por código |
| GET | `/coupon` | Listar todos |
| DELETE | `/coupon/{id}` | Deletar (soft delete) |

## Exemplo de Uso

**POST /coupon**
```json
{
  "code": "DESC10",
  "description": "Desconto de 10 reais",
  "discountValue": 10.00,
  "expirationDate": "2025-12-31",
  "published": true
}
```

**Response (201)**
```json
{
  "id": 1,
  "code": "DESC10",
  "description": "Desconto de 10 reais",
  "discountValue": 10.00,
  "expirationDate": "2025-12-31",
  "status": "ACTIVE",
  "published": true,
  "redeemed": false
}
```


