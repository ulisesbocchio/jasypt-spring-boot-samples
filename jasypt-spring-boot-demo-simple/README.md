[← Sample Catalog](../README.md#sample-catalog) · [Library Guide: Integration Modes](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/getting-started.md#2-enableencryptableproperties-without-starter-auto-configuration)

# Simple Annotation & Custom Environment Demo (`jasypt-spring-boot-demo-simple`)

Demonstrates using the core `jasypt-spring-boot` dependency without the starter jar, covering both annotation-driven activation and programmatic `StandardEncryptableEnvironment` configuration.

- **Dependency:** `jasypt-spring-boot`
- **Activation:** `@EnableEncryptableProperties` + `@EncryptablePropertySources`, or `StandardEncryptableEnvironment`
- **Key Files:** [`SimpleDemoApplication.java`](src/main/java/demo/SimpleDemoApplication.java), [`CustomEnvironmentSimpleDemoApplication.java`](src/main/java/demo/CustomEnvironmentSimpleDemoApplication.java), [`application.yml`](src/main/resources/application.yml), [`encrypted.properties`](src/main/resources/encrypted.properties)

## What It Demonstrates

This module contains two applications and matching test suites:

1. **`SimpleDemoApplication`** (`SimpleDemoApplicationTest`):
   - Enables environment-wide decryption with `@EnableEncryptableProperties`.
   - Declares `@EncryptablePropertySources` (including `ignoreResourceNotFound = true` for an optional file) and imports `TestConfig` (`@EncryptablePropertySource("classpath:encrypted2.properties")`).
   - Resolves indirect and nested placeholders such as `${SOME_ENV_VARIABLE:ENC(...)}` and `https://${user2}:${defaultPassword2}@...`.
   - Configures `jasypt.encryptor.skip-property-sources: org.springframework.boot.env.RandomValuePropertySource`.
2. **`CustomEnvironmentSimpleDemoApplication`** (`CustomEnvironmentSimpleDemoApplicationTest`):
   - Uses `StandardEncryptableEnvironment.builder().skipPropertySourceClasses(...).build()` with standard Spring `@PropertySources` — no `@EnableEncryptableProperties` annotation required.

## Running Tests

```bash
mvn -B -ntp -pl jasypt-spring-boot-demo-simple -am test
```

## Running the Application

```bash
JASYPT_ENCRYPTOR_PASSWORD=password mvn -f jasypt-spring-boot-demo-simple/pom.xml spring-boot:run
```

> Uses bundled synthetic demo values; the runner intentionally logs decrypted demo output for verification.
