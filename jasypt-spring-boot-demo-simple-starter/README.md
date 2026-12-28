[← Sample Catalog](../README.md#sample-catalog) · [Library Guide: Spring Boot Starter](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/integration-modes.md#1-spring-boot-starter-recommended)

# Simple Starter Demo (`jasypt-spring-boot-demo-simple-starter`)

Minimal example of integrating `jasypt-spring-boot-starter` with zero extra annotations.

- **Dependency:** `jasypt-spring-boot-starter`
- **Activation:** Automatic via Spring Boot auto-configuration
- **Key Files:** [`SimpleStarterDemoApplication.java`](src/main/java/demo/SimpleStarterDemoApplication.java), [`TestConfig.java`](src/main/java/demo/TestConfig.java), [`application.yml`](src/main/resources/application.yml), [`encrypted.properties`](src/main/resources/encrypted.properties)

## What It Demonstrates

Adding `jasypt-spring-boot-starter` automatically enables encryptable properties across the entire Spring `Environment`:

```xml
<dependency>
    <groupId>com.github.ulisesbocchio</groupId>
    <artifactId>jasypt-spring-boot-starter</artifactId>
    <version>${jasypt.spring.boot.version}</version>
</dependency>
```

- `application.yml` configures `jasypt.encryptor.password: ${JASYPT_ENCRYPTOR_PASSWORD:}` and defines an encrypted property (`secret2.property`).
- `TestConfig` loads `encrypted.properties` using Spring's standard `@PropertySource` — no `@EncryptablePropertySource` annotation is needed.
- `MyService` injects both decrypted values via `@Value`, and `SimpleStarterDemoApplication` reads them from `Environment`.

## Encrypt a Value for This Demo

```bash
# Using the jasypt CLI (https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/install-cli.md)
JASYPT_ENCRYPTOR_PASSWORD=password jasypt encrypt-value \
  --password-env JASYPT_ENCRYPTOR_PASSWORD \
  --value "chupacabras"

# Or using the Maven plugin
mvn -f jasypt-spring-boot-demo-simple-starter/pom.xml jasypt:encrypt-value \
  -Djasypt.encryptor.password=password \
  -Djasypt.plugin.value="chupacabras"
```

## Running Tests

```bash
mvn -B -ntp -pl jasypt-spring-boot-demo-simple-starter -am test
```

## Running the Application

```bash
JASYPT_ENCRYPTOR_PASSWORD=password mvn -f jasypt-spring-boot-demo-simple-starter/pom.xml spring-boot:run
```

> Uses bundled synthetic demo values; the runner intentionally logs decrypted demo output for verification.
