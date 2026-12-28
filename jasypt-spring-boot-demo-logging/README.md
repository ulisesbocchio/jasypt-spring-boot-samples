[← Sample Catalog](../README.md#sample-catalog) · [Library Guide: Logging System Reset](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/logging-and-native-image.md#1-logging-system-reset-reset-logging-system)

# Logging System Reset & Liquibase Demo (`jasypt-spring-boot-demo-logging`)

Demonstrates how `jasypt-spring-boot-starter` interacts with Spring Boot's early logging initialization, `java.util.logging` bridges (Liquibase), and the `jasypt.encryptor.reset-logging-system` toggle.

- **Dependency:** `jasypt-spring-boot-starter`, `spring-boot-starter-jdbc`, `h2`, `spring-boot-starter-liquibase`
- **Activation:** Automatic via Spring Boot auto-configuration
- **Key Files:** [`LoggingDemoApplication.java`](src/main/java/demo/LoggingDemoApplication.java), [`StartupLogInitializer.java`](src/main/java/demo/StartupLogInitializer.java), [`application.yml`](src/main/resources/application.yml), [`application-keep-logging.yml`](src/main/resources/application-keep-logging.yml)

## Why Logging Reset Exists

Spring Boot initializes logging before `jasypt-spring-boot` makes property sources encryptable. So that encrypted properties referenced in logging configuration get decrypted, `jasypt-spring-boot` resets the logging system and lets Spring Boot initialize it again. This app demonstrates two consequences of that reset.

### 1. Libraries Logging Through `java.util.logging` Keep Logging

Liquibase logs through `java.util.logging`, which Spring Boot bridges into SLF4J/Logback. The app runs one Liquibase changeset against an in-memory H2 database (with its password encrypted in `application.yml`), and `liquibase.*` lines continue to appear in the console after the reset:

```bash
JASYPT_ENCRYPTOR_PASSWORD=password mvn -f jasypt-spring-boot-demo-logging/pom.xml spring-boot:run
```

```text
... liquibase.changelog  : Reading from PUBLIC.DATABASECHANGELOG
... liquibase.changelog  : Table person created
```

### 2. Early Logging Customizations & `jasypt.encryptor.reset-logging-system`

`StartupLogInitializer` (registered in `META-INF/spring.factories`) attaches an appender before the application context is refreshed. With the default reset enabled, that appender is discarded:

```text
Startup log still attached to the logging system: false
```

If your logging configuration uses no encrypted properties, you can disable the reset (`application-keep-logging.yml`):

```yaml
jasypt:
  encryptor:
    reset-logging-system: false
```

```bash
JASYPT_ENCRYPTOR_PASSWORD=password mvn -f jasypt-spring-boot-demo-logging/pom.xml spring-boot:run \
  -Dspring-boot.run.profiles=keep-logging
```

```text
Startup log still attached to the logging system: true
```

## Running Tests

```bash
mvn -B -ntp -pl jasypt-spring-boot-demo-logging -am test
```
