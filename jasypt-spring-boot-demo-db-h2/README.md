[← Sample Catalog](../README.md#sample-catalog) · [Library Guide: Where Encrypted Properties Can Live](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/integration-modes.md#1-spring-boot-starter-recommended)

# H2 Datasource & Spring Data JPA Demo (`jasypt-spring-boot-demo-db-h2`)

Demonstrates encrypting `spring.datasource.password` for an H2 database accessed through Spring Data JPA.

- **Dependency:** `jasypt-spring-boot`, `spring-boot-starter-data-jpa`, `h2`
- **Activation:** `@EnableEncryptableProperties`
- **Key Files:** [`DBH2DemoApplication.java`](src/main/java/demo/DBH2DemoApplication.java), [`BootstrapApplication.java`](src/main/java/bootstrap/BootstrapApplication.java), [`PersonRepository.java`](src/main/java/demo/PersonRepository.java), [`application.yml`](src/main/resources/application.yml)

## What It Demonstrates

- `BootstrapApplication` (profile `bootstrap`) initializes the H2 database, user `ULI`, and sample `Person` records.
- `DBH2DemoApplication` connects to H2 with an encrypted `spring.datasource.password: ENC(...)` from `application.yml` and queries `PersonRepository`.
- Also verifies nested encrypted placeholder resolution (`endpoint2: https://${user2}:${defaultPassword2}@localhost:30000`).

## Running Tests

```bash
mvn -B -ntp -pl jasypt-spring-boot-demo-db-h2 -am test
```

## Running the Application

```bash
mvn -f jasypt-spring-boot-demo-db-h2/pom.xml spring-boot:run
```

> `DBH2DemoApplication` sets a synthetic demo password (`password`) and intentionally logs decrypted demo values for verification.
