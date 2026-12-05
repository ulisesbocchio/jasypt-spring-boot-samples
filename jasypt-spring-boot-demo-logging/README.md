# Sample App showing `jasypt-spring-boot-starter` and logging

Spring Boot initializes logging before `jasypt-spring-boot` makes the property sources encryptable. So that encrypted
properties used in the logging configuration get decrypted, `jasypt-spring-boot` resets the logging system and lets
Spring Boot initialize it again. This app shows two things about that reset.

## Libraries that log through `java.util.logging` keep logging

Liquibase logs through `java.util.logging`, which Spring Boot bridges into the logging system. The app runs one
Liquibase changeset against an in-memory H2 database (its password is encrypted in `application.yml`), and the
`liquibase.*` lines appear in the console after the reset:

```
JASYPT_ENCRYPTOR_PASSWORD=password mvn spring-boot:run
```

```
... liquibase.changelog  : Reading from PUBLIC.DATABASECHANGELOG
... liquibase.changelog  : Table person created
```

## Early logging customizations and `jasypt.encryptor.reset-logging-system`

`StartupLogInitializer` (registered in `META-INF/spring.factories`) adds an appender to the logging system before the
application context is refreshed. The reset discards it, so with the default settings the app prints:

```
Startup log still attached to the logging system: false
```

If your logging configuration uses no encrypted properties, you can switch the reset off. The `keep-logging` profile
does that in `application-keep-logging.yml`:

```yaml
jasypt:
  encryptor:
    reset-logging-system: false
```

```
JASYPT_ENCRYPTOR_PASSWORD=password mvn spring-boot:run -Dspring-boot.run.profiles=keep-logging
```

```
Startup log still attached to the logging system: true
```
