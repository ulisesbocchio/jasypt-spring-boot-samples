[← Sample Catalog](../README.md#sample-catalog) · [Library Guide: Asymmetric RSA Encryption](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/encrypt-with-asymmetric-rsa.md)

# Asymmetric PEM Demo (`jasypt-spring-boot-demo-simple-asymmetric`)

Demonstrates RSA asymmetric encryption/decryption using PEM-encoded keys with `jasypt-spring-boot-starter`.

- **Dependency:** `jasypt-spring-boot-starter`
- **Activation:** Automatic via Spring Boot auto-configuration
- **Key Files:** [`SimpleAsymmetricDemoApplication.java`](src/main/java/demo/SimpleAsymmetricDemoApplication.java), [`application.yml`](src/main/resources/application.yml), [`encrypted.properties`](src/main/resources/encrypted.properties), [`privatekey.pem`](src/main/resources/privatekey.pem), [`publickey.pem`](src/main/resources/publickey.pem)

## What It Demonstrates

- Configures `jasypt.encryptor.privateKeyFormat: PEM` in `application.yml` and supplies the private key via `private-key-location` or `private-key-string` (inline PEM).
- Tests verify relaxed property binding across camelCase, kebab-case, snake_case, and environment variables (`SimpleAsymmetricDemoApplicationCamelTest`, `KebabTest`, `SnakeTest`, `EnvTest`, and `SimpleEnvironmentVariableTest`).

## Encrypt a Value for This Demo

```bash
# Using the jasypt CLI
jasypt encrypt-value \
  --public-key-location file:jasypt-spring-boot-demo-simple-asymmetric/src/main/resources/publickey.pem \
  --public-key-format PEM \
  --value "theValueYouWantToEncrypt"

# Or using the Maven plugin
mvn -f jasypt-spring-boot-demo-simple-asymmetric/pom.xml jasypt:encrypt-value \
  -Dspring.config.location="file:jasypt-spring-boot-demo-simple-asymmetric/src/main/resources/application.yml" \
  -Djasypt.encryptor.public-key-format="PEM" \
  -Djasypt.encryptor.public-key-location="file:jasypt-spring-boot-demo-simple-asymmetric/src/main/resources/publickey.pem" \
  -Djasypt.plugin.value="theValueYouWantToEncrypt"
```

## Running Tests

```bash
mvn -B -ntp -pl jasypt-spring-boot-demo-simple-asymmetric -am test
```

## Running the Application

```bash
mvn -f jasypt-spring-boot-demo-simple-asymmetric/pom.xml spring-boot:run \
  -Dspring-boot.run.arguments="--jasypt.encryptor.private-key-location=classpath:privatekey.pem"
```

> Uses bundled synthetic demo keys and values; never commit real private keys to source control.
