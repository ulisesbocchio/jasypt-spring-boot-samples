[← Sample Catalog](../README.md#sample-catalog) · [Library Guide: Custom `StringEncryptor`](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/customization.md#custom-stringencryptor-bean)

# Custom `StringEncryptor` Without Starter Demo (`jasypt-spring-boot-demo-custom-encryptor-no-starter`)

Demonstrates registering a custom `StringEncryptor` bean (`jasypt.encryptor.bean: encryptorBean`) using the core `jasypt-spring-boot` dependency and `@EnableEncryptableProperties` (without `jasypt-spring-boot-starter`).

- **Dependency:** `jasypt-spring-boot`
- **Activation:** `@EnableEncryptableProperties`
- **Key Files:** [`CustomEncryptorDemoApplicationNoStarter.java`](src/main/java/demo/CustomEncryptorDemoApplicationNoStarter.java), [`application.yml`](src/main/resources/application.yml), [`encrypted.properties`](src/main/resources/encrypted.properties)

## What It Demonstrates

Mirrors [`jasypt-spring-boot-demo-custom-encryptor`](../jasypt-spring-boot-demo-custom-encryptor/README.md) without starter auto-configuration:

- `@EnableEncryptableProperties` enables property decryption on `CustomEncryptorDemoApplicationNoStarter`.
- `jasypt.encryptor.bean: encryptorBean` selects the custom `@Bean(name = "encryptorBean")` `StringEncryptor`.

> **Note:** This sample uses legacy `PBEWithMD5AndDES` with `NoIvGenerator` purely to preserve historical test-fixture compatibility. For new applications, prefer AES-256-GCM or `PBEWITHHMACSHA512ANDAES_256`.

## Running Tests

```bash
mvn -B -ntp -pl jasypt-spring-boot-demo-custom-encryptor-no-starter -am test
```

## Running the Application

```bash
mvn -f jasypt-spring-boot-demo-custom-encryptor-no-starter/pom.xml spring-boot:run
```
