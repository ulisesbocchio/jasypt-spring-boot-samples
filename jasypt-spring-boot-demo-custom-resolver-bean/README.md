[← Sample Catalog](../README.md#sample-catalog) · [Library Guide: Custom Resolver](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/custom-delimiters-and-resolvers.md#4-custom-encryptablepropertyresolver-bean)

# Custom `EncryptablePropertyResolver` Bean Demo (`jasypt-spring-boot-demo-custom-resolver-bean`)

Demonstrates registering a custom `EncryptablePropertyResolver` as a Spring `@Bean`, combining it with property-name filtering (`include-names`) and `RefreshScopeRefreshedEvent`.

- **Dependency:** `jasypt-spring-boot-starter`
- **Activation:** Automatic via Spring Boot auto-configuration + `@Bean("encryptablePropertyResolver")`
- **Key Files:** [`CustomResolverBeanDemoApplication.java`](src/main/java/demo/CustomResolverBeanDemoApplication.java), [`ResolverConfig.java`](src/main/java/demo/ResolverConfig.java), [`MyEncryptablePropertyResolver.java`](src/main/java/demo/MyEncryptablePropertyResolver.java), [`application.yml`](src/main/resources/application.yml), [`encrypted.properties`](src/main/resources/encrypted.properties)

## What It Demonstrates

- `ResolverConfig` exposes `@Bean(name = "encryptablePropertyResolver")` injecting `${jasypt.encryptor.password}`.
- `MyEncryptablePropertyResolver` decrypts values prefixed with `"{cipherr}"`.
- `application.yml` restricts decryption to matching property names using `jasypt.encryptor.property.filter.include-names: [^secret2.*]` (so `secret2.property` is decrypted while `secret.property` is left untouched).
- `CustomResolverBeanDemoApplication` publishes a `RefreshScopeRefreshedEvent` and verifies property resolution continues working cleanly after refresh.

## Running Tests

```bash
mvn -B -ntp -pl jasypt-spring-boot-demo-custom-resolver-bean -am test
```

## Running the Application

```bash
JASYPT_ENCRYPTOR_PASSWORD=password mvn -f jasypt-spring-boot-demo-custom-resolver-bean/pom.xml spring-boot:run
```

> Uses bundled synthetic demo values; the runner intentionally logs decrypted demo output for verification.
