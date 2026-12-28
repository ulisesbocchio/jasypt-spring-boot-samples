[← Sample Catalog](../README.md#sample-catalog) · [Library Guide: Custom Resolver](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/custom-delimiters-and-resolvers.md#4-custom-encryptablepropertyresolver-bean)

# Spring Security + Custom Resolver Demo (`jasypt-spring-boot-demo-web-secure-custom-resolver`)

Demonstrates combining Spring Security (`@EnableWebSecurity`) with a custom `EncryptablePropertyResolver` bean under `jasypt-spring-boot-starter`.

- **Dependency:** `jasypt-spring-boot-starter`, `spring-boot-starter-web`, `spring-boot-starter-security`
- **Activation:** Automatic via Spring Boot auto-configuration + `@Bean("encryptablePropertyResolver")`
- **Key Files:** [`SampleSecureWebApplicationWithCustomResolver.java`](src/main/java/sample/tomcat/SampleSecureWebApplicationWithCustomResolver.java), [`SampleController.java`](src/main/java/sample/tomcat/web/SampleController.java), [`application.properties`](src/main/resources/application.properties)

## What It Demonstrates

`SampleSecureWebApplicationWithCustomResolver` defines a custom `@Bean(name = "encryptablePropertyResolver")` that resolves `secret.property` directly while Spring Security protects the web endpoints with `InMemoryUserDetailsManager`.

```java
@Bean(name = "encryptablePropertyResolver")
EncryptablePropertyResolver staticResolver() {
    return value -> Optional.ofNullable(value)
            .filter(Predicate.isEqual("ENC(nrmZtkF7T0kjG/VodDvBw93Ct8EgjCA+)"))
            .map(v -> "chupacabras")
            .orElse(value);
}
```

## Running Tests

```bash
mvn -B -ntp -pl jasypt-spring-boot-demo-web-secure-custom-resolver -am test
```

## Running the Application

```bash
mvn -f jasypt-spring-boot-demo-web-secure-custom-resolver/pom.xml spring-boot:run
```

> Uses bundled synthetic demo credentials; do not deploy demo endpoints as-is with real secrets.
