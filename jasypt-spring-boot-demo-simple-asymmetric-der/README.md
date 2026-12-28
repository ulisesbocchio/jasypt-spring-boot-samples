[← Sample Catalog](../README.md#sample-catalog) · [Library Guide: DER & PEM Keys](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/encrypt-with-asymmetric-rsa.md)

# Asymmetric DER Demo (`jasypt-spring-boot-demo-simple-asymmetric-der`)

Demonstrates RSA asymmetric encryption/decryption using binary DER-encoded keys (`DER` is the default key format).

- **Dependency:** `jasypt-spring-boot-starter`
- **Activation:** Automatic via Spring Boot auto-configuration
- **Key Files:** [`SimpleAsymmetricDerDemoApplication.java`](src/main/java/demo/SimpleAsymmetricDerDemoApplication.java), [`application.yml`](src/main/resources/application.yml), [`encrypted.properties`](src/main/resources/encrypted.properties), [`private_key.der`](src/main/resources/private_key.der), [`public_key.der`](src/main/resources/public_key.der)

## What It Demonstrates

- Decrypts `secret.property` (`encrypted.properties`) and `secret2.property` (`application.yml`) using the PKCS#8 DER private key (`classpath:private_key.der`) supplied via `jasypt.encryptor.private-key-location`.
- Injects decrypted values into both `Environment` and `MyService` (`@Value`).

## Encrypt a Value for This Demo

```bash
jasypt encrypt-value \
  --public-key-location file:jasypt-spring-boot-demo-simple-asymmetric-der/src/main/resources/public_key.der \
  --public-key-format DER \
  --value "chupacabras"
```

## Running Tests

```bash
mvn -B -ntp -pl jasypt-spring-boot-demo-simple-asymmetric-der -am test
```

## Running the Application

```bash
mvn -f jasypt-spring-boot-demo-simple-asymmetric-der/pom.xml spring-boot:run \
  -Dspring-boot.run.arguments="--jasypt.encryptor.private-key-location=classpath:private_key.der"
```

> Uses bundled synthetic demo keys and values; never commit real private keys to source control.
