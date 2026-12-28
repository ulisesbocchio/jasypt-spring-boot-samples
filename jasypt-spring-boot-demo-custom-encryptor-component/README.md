[← Sample Catalog](../README.md#sample-catalog) · [Library Guide: Early-Lifecycle Rules](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/custom-encryptor.md#4-key-early-lifecycle-rules)

# Custom `StringEncryptor` Component Demo (`jasypt-spring-boot-demo-custom-encryptor-component`)

Demonstrates a `@Component("jasyptStringEncryptor")` encryptor with constructor `@Value` injection, type-based `StringEncryptor` injection, and secrets stored in environment variables.

- **Dependency:** `jasypt-spring-boot-starter`
- **Activation:** Automatic via Spring Boot auto-configuration
- **Key Files:** [`PasswordEncryptor.java`](src/main/java/demo/PasswordEncryptor.java), [`SecretService.java`](src/main/java/demo/SecretService.java), [`ComponentEncryptorDemoApplication.java`](src/main/java/demo/ComponentEncryptorDemoApplication.java), [`application.yml`](src/main/resources/application.yml)

## What It Demonstrates

The custom encryptor of this app is a `@Component` with constructor injection instead of a `@Bean` method. `jasypt-spring-boot` finds it by its bean name:

```java
@Component("jasyptStringEncryptor")
public class PasswordEncryptor implements StringEncryptor {

    public PasswordEncryptor(@Value("${jasypt.encryptor.password}") String password) {
        ...
    }
}
```

Two important behaviors are verified:

- An encrypted environment variable makes `jasypt-spring-boot` resolve the encryptor very early in startup, before Spring registers bean post-processors; the component is still created with its constructor argument injected.
- `SecretService` injects a `StringEncryptor` by type and receives `PasswordEncryptor`. The default encryptor defined by `jasypt-spring-boot` is a fallback bean, so it does not collide.

## Supported and Tested Cases

`ComponentEncryptorDemoApplicationTest` starts the real application and verifies:

- Decryption of values from `application.yml`, read through both the `Environment` and the injected service.
- An encrypted environment variable read by its original name and relaxed `demo.api-key` name.
- Constructor-injected `@Value` configuration on the custom encryptor during early startup.
- Injection by `StringEncryptor` type selecting the component, with the same instance used by the service.
- An encryption/decryption round trip through that component.

## Running Tests

```bash
mvn -B -ntp -pl jasypt-spring-boot-demo-custom-encryptor-component -am test
```

## Running the Application

```bash
JASYPT_ENCRYPTOR_PASSWORD=password \
DEMO_API_KEY='ENC(qfcvVkKtrI2oKogs5KO4rlZEH8RqcQrYHgclDB/V+GwYJDTcIKZJl6N0WMiX/r5gaI8zSdMSEuWNluikV9jaug==)' \
mvn -f jasypt-spring-boot-demo-custom-encryptor-component/pom.xml spring-boot:run
```

Expected output:

```text
Secret from application.yml: chupacabras
API key from the DEMO_API_KEY environment variable: key-from-the-environment
Encryptor injected by type: PasswordEncryptor
```

> Use only the bundled synthetic credentials and values when running the demo: its runner deliberately logs decrypted example values. Run tests against a locally installed library build using the version override in the [root README](../README.md#testing-against-a-local-library-checkout).
