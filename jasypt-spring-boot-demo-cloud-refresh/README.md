[← Sample Catalog](../README.md#sample-catalog) · [Library Guide: Runtime Refresh & Cache Invalidation](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/customization.md#cache-invalidation--runtime-refresh-spring-cloud--kubernetes)

# Spring Cloud Refresh & Per-Profile Passwords Demo (`jasypt-spring-boot-demo-cloud-refresh`)

A Spring Boot application with `jasypt-spring-boot-starter` and Spring Cloud's `/actuator/refresh`, demonstrating per-profile encryptor passwords, external YAML updates, and `@RefreshScope` rebinding.

- **Dependency:** `jasypt-spring-boot-starter`, `spring-boot-starter-web`, `spring-boot-starter-actuator`, `spring-cloud-starter`
- **Activation:** Automatic via Spring Boot auto-configuration
- **Key Files:** [`CloudRefreshDemoApplication.java`](src/main/java/demo/CloudRefreshDemoApplication.java), [`DemoProperties.java`](src/main/java/demo/DemoProperties.java), [`Greeter.java`](src/main/java/demo/Greeter.java), [`application.yml`](src/main/resources/application.yml), [`application-prepub.yml`](src/main/resources/application-prepub.yml)

## How It Works

- `application.yml` defines an encrypted `demo.api-key` and the default encryptor password.
- `application-prepub.yml` defines its own encryptor password and overrides `demo.api-key` with a value encrypted under that profile's password. While `prepub` is active, the overridden value in `application.yml` cannot be decrypted — and never needs to be.
- `overrides.yml` is imported externally (`spring.config.import: optional:file:${demo.overrides:./overrides.yml}`) and can change while the application runs.

`POST /actuator/refresh` makes Spring Cloud inspect every property of every property source to detect changes, including the overridden value in `application.yml`. Refresh succeeds anyway, and updated encrypted values in `overrides.yml` reach both `@ConfigurationProperties` and `@RefreshScope` beans decrypted.

## Supported and Tested Cases

`CloudRefreshDemoApplicationTest` starts a real HTTP server with the `prepub` profile and verifies:

- The active profile's encrypted API key is decrypted using that profile's password.
- `POST /actuator/refresh` succeeds even though a lower-priority, overridden value was encrypted with the other password.
- Updating an external imported YAML file changes the decrypted value observed through both `@ConfigurationProperties` and a `@RefreshScope` bean.
- A second update and refresh replaces the first value rather than retaining stale cached plaintext.

## Running Tests

```bash
mvn -B -ntp -pl jasypt-spring-boot-demo-cloud-refresh -am test
```

## Try It Locally

Starting from the repository root, enter the `jasypt-spring-boot-demo-cloud-refresh/` module directory so `overrides.yml` is written in the same working directory where `spring-boot:run` launches the app:

```bash
cd jasypt-spring-boot-demo-cloud-refresh
export DEFAULT_ENCRYPTOR_PASSWORD=password
export PREPUB_ENCRYPTOR_PASSWORD=prepub-password
mvn spring-boot:run -Dspring-boot.run.profiles=prepub
```

In a second terminal inside `jasypt-spring-boot-demo-cloud-refresh/`:

```bash
curl localhost:8080/demo
# {"apiKey":"prepub-api-key","greeting":"not configured","refreshScopedGreeting":"not configured"}
```

Encrypt a new greeting with the active profile's password, write it to `jasypt-spring-boot-demo-cloud-refresh/overrides.yml`, and trigger a refresh:

```bash
mvn jasypt:encrypt-value \
  -Djasypt.encryptor.password=prepub-password \
  -Djasypt.plugin.value="hello"
echo 'demo.greeting: ENC(...the output of the command above...)' > overrides.yml
curl -X POST localhost:8080/actuator/refresh
curl localhost:8080/demo
# {"apiKey":"prepub-api-key","greeting":"hello","refreshScopedGreeting":"hello"}
```

> The exposed demo endpoints return synthetic plaintext for verification; do not deploy this configuration with real secrets. Run against a locally installed library build using the version override in the [root README](../README.md#testing-against-a-local-library-checkout).
