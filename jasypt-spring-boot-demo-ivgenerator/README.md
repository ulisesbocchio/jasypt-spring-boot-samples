[← Sample Catalog](../README.md#sample-catalog) · [Library Guide: PBE Encryption](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/encrypt-with-pbe-password.md)

# PBE with IV Generator Demo (`jasypt-spring-boot-demo-ivgenerator`)

Demonstrates property-driven `PBEWITHHMACSHA512ANDAES_256` encryption with `RandomIvGenerator` and custom `refreshed-event-classes`.

- **Dependency:** `jasypt-spring-boot-starter`
- **Activation:** Automatic via Spring Boot auto-configuration
- **Key Files:** [`SimplePBEWITHHMACSHA512ANDAES_256DemoApplication.java`](src/main/java/demo/SimplePBEWITHHMACSHA512ANDAES_256DemoApplication.java), [`application.yml`](src/main/resources/application.yml), [`encrypted.properties`](src/main/resources/encrypted.properties)

## What It Demonstrates

Configures PBE with an explicit IV generator and cache-invalidation event class directly in `application.yml`:

```yaml
jasypt:
  encryptor:
    algorithm: PBEWITHHMACSHA512ANDAES_256
    ivGeneratorClassname: com.ulisesbocchio.jasyptspringboot.crypto.RandomIvGenerator
    refreshed-event-classes:
      - org.springframework.boot.context.event.ApplicationStartedEvent
```

Both `secret.property` (loaded via `@PropertySource` in `TestConfig`) and `secret2.property` (`application.yml`) are decrypted and injected into `Environment` and `MyService`.

## Running Tests

```bash
mvn -B -ntp -pl jasypt-spring-boot-demo-ivgenerator -am test
```

## Running the Application

```bash
JASYPT_ENCRYPTOR_PASSWORD=password mvn -f jasypt-spring-boot-demo-ivgenerator/pom.xml spring-boot:run
```

> Uses bundled synthetic demo values; the runner intentionally logs decrypted demo output for verification.
