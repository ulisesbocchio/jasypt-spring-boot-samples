[← Sample Catalog](../README.md#sample-catalog) · [Library Guide: Passing the Master Password](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/encrypt-with-pbe-password.md#1-prepare-your-master-password)

# No-Password Demo (`jasypt-spring-boot-demo-no-password`)

Verifies that an application with `jasypt-spring-boot` enabled starts cleanly without `jasypt.encryptor.password` when no `ENC(...)` properties are present.

- **Dependency:** `jasypt-spring-boot`
- **Activation:** `@EnableEncryptableProperties` + `StandardEncryptableEnvironment`
- **Key Files:** [`NoPasswordDemoApplication.java`](src/main/java/demo/NoPasswordDemoApplication.java), [`application.yml`](src/main/resources/application.yml)

## What It Demonstrates

Because the default encryptor is initialized lazily, omitting `jasypt.encryptor.password` (or leaving `${JASYPT_ENCRYPTOR_PASSWORD:}` blank) does not fail application startup or tests unless an actual `ENC(...)` property needs to be decrypted.

## Running Tests

```bash
mvn -B -ntp -pl jasypt-spring-boot-demo-no-password -am test
```

## Running the Application

```bash
mvn -f jasypt-spring-boot-demo-no-password/pom.xml spring-boot:run
```
