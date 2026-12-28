[← Sample Catalog](../README.md#sample-catalog) · [Library Guide: Getting Started](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/integration-modes.md)

# Main Demo Application (`jasypt-spring-boot-demo`)

Broad integration sample exercising multiple Spring property mechanisms together with `jasypt-spring-boot`.

- **Dependency:** `jasypt-spring-boot`
- **Activation:** `@EnableEncryptableProperties`
- **Key Files:** [`DemoApplication.java`](src/main/java/demo/DemoApplication.java), [`ItemConfig.java`](src/main/java/demo/ItemConfig.java), [`application.yml`](src/main/resources/application.yml), [`testConfig.xml`](src/main/resources/testConfig.xml)

## What It Demonstrates

- **`@EnableEncryptableProperties`:** Bootstraps decryption across the entire Spring `Environment` without the starter jar.
- **`@PropertySource` & `@EncryptablePropertySource`:** Loads encrypted `.properties` files (`encrypted.properties`, `encrypted2.properties`) and an encrypted YAML file (`encrypted3.yml`), plus an optional missing resource (`ignoreResourceNotFound = true` in `TestConfig`).
- **`@ConfigurationProperties`:** Binds encrypted values from `application.yml` into `ItemConfig` (`@EnableConfigurationProperties(ItemConfig.class)`).
- **`@ImportResource`:** Resolves encrypted properties referenced inside Spring XML bean definitions (`classpath:/testConfig.xml`).
- **`@Value` & Custom Encryptor Bean:** Injects decrypted values into `SimpleBean` and `MyService` using a custom `@Bean("encryptorBean")` configured via `jasypt.encryptor.bean`.

## Running Tests

```bash
mvn -B -ntp -pl jasypt-spring-boot-demo -am test
```

## Running the Application

```bash
FOO_BAR='ENC(nrmZtkF7T0kjG/VodDvBw93Ct8EgjCA+)' \
mvn -f jasypt-spring-boot-demo/pom.xml spring-boot:run
```

> Uses bundled synthetic demo values; the runner intentionally logs decrypted demo output for verification.
