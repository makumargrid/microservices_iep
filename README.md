# Library Management Microservices System

Welcome to the Library Management Microservices project! This repository contains a robust, distributed backend system for managing a library's core operations. It is built using Java 17, Spring Boot 3.x, and Spring Cloud, leveraging modern cloud-native patterns to ensure the system is scalable, resilient, and observable.

## System Architecture

The project is split into several independent microservices, each handling a distinct domain boundary:

*   **API Gateway (`api-gateway`):** Built with Spring Cloud Gateway, this service acts as the single entry point for all external traffic. It routes requests to the appropriate backend service and handles edge-level security concerns.
*   **Discovery Server (`discovery-server`):** Utilizes Netflix Eureka to provide dynamic service registration and discovery. Microservices register themselves here, allowing the Gateway and other services to locate them without relying on hard-coded IP addresses.
*   **Users Service (`users-service`):** Manages user accounts, profiles, and handles authentication/authorization.
*   **Books Service (`books-service`):** The core catalog service managing the library's inventory, book metadata, and search functionalities.
*   **Library Service (`library-service`):** A composite service that aggregates data. For example, it handles borrowing operations by interacting with both the Users Service (to verify user standing) and the Books Service (to verify inventory).

### Key Features & Patterns

*   **Security:** All APIs are secured using JWT (JSON Web Tokens) and Role-Based Access Control (RBAC). The Gateway verifies incoming tokens, and individual services enforce role constraints.
*   **Resilience:** Inter-service communication is protected by **Resilience4J** circuit breakers. If a downstream service (like Books) goes down, the Library service degrades gracefully instead of crashing.
*   **Observability Stack:**
    *   **Logs:** Centralized logging using the ELK stack (Elasticsearch, Logstash, Kibana). All Spring Boot services push structured logs directly to Logstash.
    *   **Metrics:** Prometheus scraps `/actuator/prometheus` endpoints on all services, which can be visualized in Grafana.
    *   **Tracing:** Distributed tracing is implemented using Micrometer Tracing and Zipkin, allowing you to trace a single request as it hops from the Gateway through the various internal services.

## Prerequisites

To run this project locally, you will need:
*   [Java 17](https://adoptium.net/) or higher
*   [Maven](https://maven.apache.org/) (or use the included wrapper)
*   [Docker](https://www.docker.com/) and Docker Compose (critical for spinning up the infrastructure and databases)

## Running the Application Locally

The easiest way to get everything running is to use the provided `docker-compose.yml` file. It will spin up the Postgres databases, the observability stack, the Discovery Server, the API Gateway, and all the core microservices.

### 1. Build the Services

Before starting Docker, you should compile the Java code so Docker can build the images properly.

```bash
mvn clean install -DskipTests
```

### 2. Start the Infrastructure

From the root directory where the `docker-compose.yml` file is located, run:

```bash
docker-compose up -d
```

*Note: The first startup might take a few minutes as Docker pulls the necessary images (Postgres, Elasticsearch, Zipkin, etc.) and compiles the Spring Boot containers.*

### 3. Verify the Deployment

You can check if everything started up correctly by visiting the Eureka Dashboard. Give it a minute or two for the services to boot up and register themselves.

*   **Eureka Dashboard:** `http://localhost:8761`
*   **API Gateway:** `http://localhost:8080`
*   **Zipkin (Tracing):** `http://localhost:9411`
*   **Kibana (Logs):** `http://localhost:5601`
*   **Grafana (Metrics):** `http://localhost:3000`

### 4. Stopping the Environment

To stop and remove all containers, networks, and images created by `up`, run:

```bash
docker-compose down
```

If you want to wipe the database volumes as well, you can append the `-v` flag:

```bash
docker-compose down -v
```

## Curriculum Reference Guide

If you are a student or reviewer tracking the progressive implementation of features (like Load Balancing, Service Discovery, Security, etc.) for the capstone requirements, please refer to the `curriculum_reference_guide.md` file included in the root of this repository. It contains the exact code snippets, configuration, and Git commands to reconstruct the capstone tasks on isolated branches.
