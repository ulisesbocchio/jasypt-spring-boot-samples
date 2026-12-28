[← Sample Catalog](../README.md#sample-catalog) · [Library Guide: Custom Resolver](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/custom-delimiters-and-resolvers.md#4-custom-encryptablepropertyresolver-bean)

# Custom `EncryptablePropertyResolver` Demo (`jasypt-spring-boot-demo-custom-resolver`)

Demonstrates wiring a custom `EncryptablePropertyResolver` (handling `{cipher}`-prefixed values) directly into `StandardEncryptableEnvironment` without the starter jar.

- **Dependency:** `jasypt-spring-boot`
- **Activation:** `StandardEncryptableEnvironment.builder().resolver(...)`
- **Key Files:** [`CustomResolverDemoApplication.java`](src/main/java/demo/CustomResolverDemoApplication.java), [`MyEncryptablePropertyResolver.java`](src/main/java/demo/MyEncryptablePropertyResolver.java), [`application.yml`](src/main/resources/application.yml), [`encrypted.properties`](src/main/resources/encrypted.properties)

## What It Demonstrates

- `MyEncryptablePropertyResolver` inspects values starting with `"{cipher}"` and decrypts them with its own internal encryptor (any custom encryption library or strategy can be plugged in here).
- `CustomResolverDemoApplication` passes the resolver directly to `StandardEncryptableEnvironment`:
  ```java
  new SpringApplicationBuilder()
          .environment(StandardEncryptableEnvironment.builder()
                  .resolver(new MyEncryptablePropertyResolver(password.toCharArray()))
                  .build())
          .sources(CustomResolverDemoApplication.class)
          .build(args)
          .run();
  ```
- For a starter-managed `@Bean` alternative (no custom `Environment`), see [`jasypt-spring-boot-demo-custom-resolver-bean`](../jasypt-spring-boot-demo-custom-resolver-bean/README.md).

## Running Tests

```bash
mvn -B -ntp -pl jasypt-spring-boot-demo-custom-resolver -am test
```

## Running the Application

```bash
mvn -f jasypt-spring-boot-demo-custom-resolver/pom.xml spring-boot:run \
  -Dspring-boot.run.jvmArguments="-Djasypt.encryptor.password=password"
```

> Uses bundled synthetic demo values; the runner intentionally logs decrypted demo output for verification.
