# Repository Guidelines

## Project Structure & Module Organization
This repository contains four Spring Boot microservices as sibling modules: `order-service`, `payment-service`, `inventory-service`, and `notification-service`.
Each service follows the standard Maven layout:
- `src/main/java/com/ducbao/<service>/` for application code
- `src/main/resources/application.properties` for runtime configuration
- `src/test/java/com/ducbao/<service>/` for tests

The root `pom.xml` is currently empty, so build and test commands should be run from each service directory.

## Build, Test, and Development Commands
Run commands inside a service folder (example: `cd order-service`).
- `./mvnw clean test` (Windows: `mvnw.cmd clean test`): compile and run unit/integration tests
- `./mvnw spring-boot:run`: start the service locally
- `./mvnw clean package`: build an executable JAR in `target/`
- `./mvnw spring-boot:build-image`: build an OCI image using Spring Boot plugin

## Coding Style & Naming Conventions
- Language/toolchain: Java 21, Spring Boot 3.5.x, Maven Wrapper.
- Use 4-space indentation and UTF-8 source files.
- Keep package names lowercase (for example `com.ducbao.orderservice`).
- Use `PascalCase` for classes, `camelCase` for methods/fields, and `UPPER_SNAKE_CASE` for constants.
- Prefer constructor injection and small, single-responsibility Spring components.

## Testing Guidelines
- Framework: Spring Boot Test (JUnit 5 via `spring-boot-starter-test`).
- Test classes should end with `Tests` (for example `OrderServiceApplicationTests`).
- Add tests alongside feature work; cover happy path and validation/error behavior.
- Run `mvnw.cmd test` before opening a PR.

## Commit & Pull Request Guidelines
Git history is not available in this workspace snapshot, so follow a Conventional Commits style:
- `feat(order): add order status endpoint`
- `fix(payment): handle null transaction id`

PRs should include:
- a short problem/solution summary
- impacted service(s)
- test evidence (command + result)
- related issue link (if available)
- sample request/response when API behavior changes

## Security & Configuration Tips
- Do not commit secrets in `application.properties`; use environment variables or externalized config.
- Keep service-specific ports, DB, Redis, and Kafka settings scoped per module.
