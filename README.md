# Library Microservices

This repository evolves the original in-memory library project into a Spring Boot microservices monorepo.

## Modules

- `common-contracts`
- `users-service`
- `books-service`
- `library-service`
- `discovery-server`
- `api-gateway`

## Local run

```bash
mvn test
docker compose up -d --build
```

## Initial service ports

- Users service: `8081`
- Books service: `8082`
- Library service: `8083`

## Load Balancing

Set `APP_LOADBALANCER_STRATEGY` in `library-service` to:

- `round-robin` to rotate calls across instances
- `random` to spread traffic randomly across instances
