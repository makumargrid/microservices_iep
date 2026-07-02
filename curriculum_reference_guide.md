# Library Microservices: Curriculum Reference Guide

This document provides the exact code changes, configuration updates, and Git commands required to implement the 10 curriculum tasks. You can use these steps to reproduce the features on a clean branch, ensuring they are isolated as required.

---

## 1. Submodules Integration

### Explanation & Code

**Goal:** Allow the Library API to communicate synchronously with the Users and Books APIs.

**Configuration (`application.yml` in `library-service`):**
```yaml
app:
  services:
    users:
      url: ${USERS_SERVICE_URL:http://localhost:8081}
    books:
      url: ${BOOKS_SERVICE_URL:http://localhost:8082}
```

**Code (`LibraryClient.java` in `library-service`):**
```java
package com.library.library.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class LibraryClient {
    private final RestTemplate restTemplate;
    private final String usersUrl;
    private final String booksUrl;

    public LibraryClient(RestTemplate restTemplate, 
                         @Value("${app.services.users.url}") String usersUrl,
                         @Value("${app.services.books.url}") String booksUrl) {
        this.restTemplate = restTemplate;
        this.usersUrl = usersUrl;
        this.booksUrl = booksUrl;
    }

    public Object getUser(Long id) {
        return restTemplate.getForObject(usersUrl + "/api/users/" + id, Object.class);
    }
    
    public Object getBook(Long id) {
        return restTemplate.getForObject(booksUrl + "/api/books/" + id, Object.class);
    }
}
```

**Docker Compose (`docker-compose.yml` base setup):**
```yaml
services:
  users-service:
    build: ./users-service
    ports: ["8081:8080"]
  books-service:
    build: ./books-service
    ports: ["8082:8080"]
  library-service:
    build: ./library-service
    ports: ["8083:8080"]
    environment:
      - USERS_SERVICE_URL=http://users-service:8080
      - BOOKS_SERVICE_URL=http://books-service:8080
```

### Git Execution
```bash
git checkout main
git checkout -b submodules-integration
git add library-service/src/main/java/com/library/library/client/LibraryClient.java
git add library-service/src/main/resources/application.yml
git add docker-compose.yml
git commit -m "feat: integrate submodules using RestTemplate"
git push -u origin submodules-integration
```

---

## 2. Service Discovery

### Explanation & Code

**Goal:** Use Eureka for dynamic service routing instead of hardcoded URLs.

**Dependencies (All Services `pom.xml`):**
```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
</dependency>
```
*(Eureka Server `pom.xml` gets `spring-cloud-starter-netflix-eureka-server`)*

**Eureka Server (`DiscoveryServerApplication.java`):**
```java
package com.library.discovery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@SpringBootApplication
@EnableEurekaServer
public class DiscoveryServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(DiscoveryServerApplication.class, args);
    }
}
```

**Configuration (Client `application.yml`):**
```yaml
eureka:
  client:
    service-url:
      defaultZone: http://eureka-server:8761/eureka
```

**Docker Compose Addition:**
```yaml
  eureka-server:
    build: ./discovery-server
    ports: ["8761:8761"]
```

### Git Execution
```bash
git checkout main
git checkout -b service-discovery
git add .
git commit -m "feat: implement Eureka service discovery"
git push -u origin service-discovery
```

---

## 3. Load Balancing

### Explanation & Code

**Goal:** Enable client-side load balancing via Spring Cloud LoadBalancer.

**Dependency (`library-service/pom.xml`):**
```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-loadbalancer</artifactId>
</dependency>
```

**Configuration (`RestTemplateConfig.java` in `library-service`):**
```java
package com.library.library.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestTemplateConfig {
    @Bean
    @LoadBalanced
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
```
*Note: You can tweak algorithms by defining a custom `ReactorLoadBalancer<ServiceInstance>` bean (e.g., `RandomLoadBalancer` instead of the default Round Robin).*

### Git Execution
```bash
git checkout main
git checkout -b load-balancing
git add .
git commit -m "feat: add client-side load balancing"
git push -u origin load-balancing
```

---

## 4. API Gateway

### Explanation & Code

**Goal:** Centralize entry points using Spring Cloud Gateway.

**Dependency (`api-gateway/pom.xml`):**
```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-gateway</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
</dependency>
```

**Configuration (`application.yml` in `api-gateway`):**
```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: users-service
          uri: lb://users-service
          predicates:
            - Path=/api/users/**
        - id: books-service
          uri: lb://books-service
          predicates:
            - Path=/api/books/**
        - id: library-service
          uri: lb://library-service
          predicates:
            - Path=/api/library/**
```

**Docker Compose Addition:**
```yaml
  api-gateway:
    build: ./api-gateway
    ports: ["8080:8080"]
    depends_on: [eureka-server, users-service, books-service, library-service]
```

### Git Execution
```bash
git checkout main
git checkout -b api-gateway
git add .
git commit -m "feat: setup API gateway routing"
git push -u origin api-gateway
```

---

## 5. Search Endpoints and Pagination

### Explanation & Code

**Goal:** Implement Pageable interfaces in controllers and repositories.

**Repository Example (`BookRepository.java`):**
```java
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<BookEntity, Long> {
    Page<BookEntity> findByTitleContainingIgnoreCase(String title, Pageable pageable);
}
```

**Controller Example (`BookController.java`):**
```java
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books")
public class BookController {
    
    @GetMapping("/search")
    public Page<BookDto> searchBooks(@RequestParam String query, Pageable pageable) {
        return bookService.searchBooks(query, pageable);
    }
}
```

### Git Execution
```bash
git checkout main
git checkout -b search-and-pagination
git add .
git commit -m "feat: add pagination and search capabilities"
git push -u origin search-and-pagination
```

---

## 6. Resilience (Circuit Breaker)

### Explanation & Code

**Goal:** Add Resilience4J to handle downstream failures gracefully.

**Dependency (`library-service/pom.xml`):**
```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-circuitbreaker-resilience4j</artifactId>
</dependency>
```

**Code Integration (`LibraryClient.java`):**
```java
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

@Component
public class LibraryClient {

    @CircuitBreaker(name = "usersService", fallbackMethod = "fallbackUser")
    public Object getUser(Long id) {
        return restTemplate.getForObject("http://users-service/api/users/" + id, Object.class);
    }

    public Object fallbackUser(Long id, Throwable t) {
        return new FallbackUserDto(id, "Service Unavailable");
    }
}
```

**Configuration (`application.yml`):**
```yaml
resilience4j:
  circuitbreaker:
    instances:
      usersService:
        slidingWindowSize: 5
        failureRateThreshold: 50
        waitDurationInOpenState: 10s
        permittedNumberOfCallsInHalfOpenState: 3
```

### Git Execution
```bash
git checkout main
git checkout -b resilience
git add .
git commit -m "feat: implement Resilience4J circuit breakers"
git push -u origin resilience
```

---

## 7. Web Security

### Explanation & Code

**Goal:** Secure the APIs with JWT and RBAC.

**Dependency (All Services):**
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
</dependency>
```

**Security Configuration (`SecurityConfig.java` in a service):**
```java
@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationConverter jwtAuthenticationConverter) throws Exception {
        return http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter)))
            .build();
    }
}
```

### Git Execution
```bash
git checkout main
git checkout -b web-security
git add .
git commit -m "feat: secure endpoints with JWT and RBAC"
git push -u origin web-security
```

---

## 8. Logs (Observability)

### Explanation & Code

**Goal:** Centralize logs using ELK/Logstash.

**Dependency (`pom.xml`):**
```xml
<dependency>
    <groupId>net.logstash.logback</groupId>
    <artifactId>logstash-logback-encoder</artifactId>
    <version>8.0</version>
</dependency>
```

**Logback Config (`src/main/resources/logback-spring.xml`):**
```xml
<configuration>
    <appender name="LOGSTASH" class="net.logstash.logback.appender.LogstashTcpSocketAppender">
        <destination>${LOGSTASH_HOST:localhost}:${LOGSTASH_PORT:5000}</destination>
        <encoder class="net.logstash.logback.encoder.LogstashEncoder" />
    </appender>
    <root level="INFO">
        <appender-ref ref="LOGSTASH" />
    </root>
</configuration>
```

**Docker Compose (ELK):**
```yaml
  logstash:
    image: docker.elastic.co/logstash/logstash:8.15.2
    ports: ["5000:5000"]
    volumes: ["./logstash.conf:/usr/share/logstash/pipeline/logstash.conf:ro"]
```

### Git Execution
```bash
git checkout main
git checkout -b logs
git add .
git commit -m "feat: centralize logs with Logstash"
git push -u origin logs
```

---

## 9. Metrics (Observability)

### Explanation & Code

**Goal:** Expose Prometheus metrics via Actuator.

**Dependency (`pom.xml`):**
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-registry-prometheus</artifactId>
</dependency>
```

**Configuration (`application.yml`):**
```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,prometheus
```

**Docker Compose:**
```yaml
  prometheus:
    image: prom/prometheus:v2.55.0
    ports: ["9090:9090"]
    volumes: ["./prometheus.yml:/etc/prometheus/prometheus.yml:ro"]
```

### Git Execution
```bash
git checkout main
git checkout -b metrics
git add .
git commit -m "feat: expose prometheus metrics"
git push -u origin metrics
```

---

## 10. Traces (Observability)

### Explanation & Code

**Goal:** Add distributed tracing with Micrometer and Zipkin.

**Dependency (`pom.xml`):**
```xml
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-tracing-bridge-brave</artifactId>
</dependency>
<dependency>
    <groupId>io.zipkin.reporter2</groupId>
    <artifactId>zipkin-reporter-brave</artifactId>
</dependency>
```

**Configuration (`application.yml`):**
```yaml
management:
  tracing:
    sampling:
      probability: 1.0
  zipkin:
    tracing:
      endpoint: http://zipkin:9411/api/v2/spans
```

**Docker Compose:**
```yaml
  zipkin:
    image: openzipkin/zipkin:2.24.3
    ports: ["9411:9411"]
```

### Git Execution
```bash
git checkout main
git checkout -b traces
git add .
git commit -m "feat: add distributed tracing with Zipkin"
git push -u origin traces
```
