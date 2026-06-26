# Contributing

Thanks for taking a look at this project.

## Local Setup

1. Start PostgreSQL with `docker compose up -d`
2. Run the app with `mvn spring-boot:run`
3. Explore the API through `http://localhost:8080/swagger-ui.html`

## Development Standards

- keep controllers thin
- keep business rules in the domain or application layer
- do not expose persistence entities from the API layer
- add Flyway migrations for schema changes
- prefer tests for meaningful business rules and regression coverage

## Verification

Before opening a PR or sharing changes, run:

```bash
mvn clean verify
mvn test
```
