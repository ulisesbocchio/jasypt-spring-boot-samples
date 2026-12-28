[← Sample Catalog](../README.md#sample-catalog) · [Library Guide: Getting Started](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/integration-modes.md)

# Spring Security Web Demo (`jasypt-spring-boot-demo-web-secure`)

Demonstrates `jasypt-spring-boot-starter` alongside Spring Security (`@EnableWebSecurity` and `InMemoryUserDetailsManager`).

- **Dependency:** `jasypt-spring-boot-starter`, `spring-boot-starter-web`, `spring-boot-starter-security`
- **Activation:** Automatic via Spring Boot auto-configuration
- **Key Files:** [`SampleSecureWebApplication.java`](src/main/java/sample/tomcat/SampleSecureWebApplication.java), [`SampleController.java`](src/main/java/sample/tomcat/web/SampleController.java), [`JasyptController.java`](src/main/java/sample/tomcat/web/JasyptController.java), [`application.properties`](src/main/resources/application.properties)

## What It Demonstrates

- Configures Spring Security with `@EnableWebSecurity` and an `InMemoryUserDetailsManager` bean backed by `security.user.name` and `security.user.password`.
- Decrypts `secret.property` from `application.properties` for `SampleController` (`GET /`) and injects `StringEncryptor` into `JasyptController`.

## Running Tests

```bash
mvn -B -ntp -pl jasypt-spring-boot-demo-web-secure -am test
```

## Running the Application

```bash
JASYPT_ENCRYPTOR_PASSWORD=password mvn -f jasypt-spring-boot-demo-web-secure/pom.xml spring-boot:run
```

> Uses bundled synthetic demo credentials; do not deploy demo endpoints as-is with real secrets.
