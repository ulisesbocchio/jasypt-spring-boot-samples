[← Sample Catalog](../README.md#sample-catalog) · [Library Guide: Spring Cloud & Runtime Refresh](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/customization.md#cache-invalidation--runtime-refresh-spring-cloud--kubernetes)

# Spring Cloud Config Client Demo (`jasypt-spring-boot-demo-cloud-config`)

Demonstrates integrating `jasypt-spring-boot` (without the starter jar) with Spring Cloud Config legacy bootstrap so encrypted properties in `bootstrap.yml` (including the config server URI) are decrypted during bootstrap.

- **Dependency:** `jasypt-spring-boot`, `spring-cloud-starter-bootstrap`, `spring-cloud-starter-config`
- **Activation:** `@EnableEncryptableProperties` + manual bootstrap hookup in [`META-INF/spring.factories`](src/main/resources/META-INF/spring.factories)
- **Key Files:** [`CloudConfigDemoApplication.java`](src/main/java/demo/CloudConfigDemoApplication.java), [`bootstrap.yml`](src/main/resources/bootstrap.yml), [`application.yml`](src/main/resources/application.yml), [`META-INF/spring.factories`](src/main/resources/META-INF/spring.factories)

## What It Demonstrates

When using `jasypt-spring-boot` directly (instead of `jasypt-spring-boot-starter`) with Spring Cloud bootstrap, [`META-INF/spring.factories`](src/main/resources/META-INF/spring.factories) registers `EnableEncryptablePropertiesConfiguration` as a `BootstrapConfiguration`:

```properties
org.springframework.cloud.bootstrap.BootstrapConfiguration=com.ulisesbocchio.jasyptspringboot.configuration.EnableEncryptablePropertiesConfiguration
```

> This manual registration is only needed when using `jasypt-spring-boot` + `@EnableEncryptableProperties`; `jasypt-spring-boot-starter` registers bootstrap configuration automatically.

- `bootstrap.yml` disables remote config fetching by default for unit tests, and enables `uri: http://${secret-domain}:8888` (with an encrypted `secret-domain`) under the `compose` profile.

## Running Tests (No Docker Required)

```bash
mvn -B -ntp -pl jasypt-spring-boot-demo-cloud-config -am test
```

## Building & Running with Docker Compose

From `jasypt-spring-boot-demo-cloud-config/`:

```bash
./run.sh -b
```

> Requires Docker; uses bundled synthetic demo credentials.
