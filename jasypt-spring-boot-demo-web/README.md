[← Sample Catalog](../README.md#sample-catalog) · [Library Guide: Proxy vs Wrapper Mode](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/filtering-and-proxy-mode.md#3-preserve-concrete-propertysource-classes-proxy-property-sources)

# Embedded Tomcat Web Demo (`jasypt-spring-boot-demo-web`)

Demonstrates `jasypt-spring-boot-starter` in a Spring Boot web application with embedded Tomcat, plus `jasypt.encryptor.proxy-property-sources=true` verification.

- **Dependency:** `jasypt-spring-boot-starter`, `spring-boot-starter-web`
- **Activation:** Automatic via Spring Boot auto-configuration
- **Key Files:** [`SampleWebApplication.java`](src/main/java/sample/tomcat/SampleWebApplication.java), [`SampleController.java`](src/main/java/sample/tomcat/web/SampleController.java), [`JasyptController.java`](src/main/java/sample/tomcat/web/JasyptController.java), [`application.properties`](src/main/resources/application.properties)

## What It Demonstrates

- `SampleController` injects `@Value("${secret.property}")` decrypted from `application.properties` and exposes `GET /`.
- `JasyptController` injects `StringEncryptor` and exposes `POST /encrypt?text=...` for synthetic demo verification.
- **`SampleWebApplicationProxyPropertySourcesTest`** runs the same application with `jasypt.encryptor.proxy-property-sources=true`, verifying that each `PropertySource` preserves its concrete class via CGLIB proxying instead of wrapping (useful when code inspects concrete `PropertySource` types).

## Running Tests

```bash
mvn -B -ntp -pl jasypt-spring-boot-demo-web -am test
```

## Running the Application

```bash
JASYPT_ENCRYPTOR_PASSWORD=password mvn -f jasypt-spring-boot-demo-web/pom.xml spring-boot:run
```

> Demo endpoints intentionally return/log decrypted synthetic values; do not deploy this configuration with real secrets.
