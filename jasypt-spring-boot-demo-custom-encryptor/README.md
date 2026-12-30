[← Sample Catalog](../README.md#sample-catalog) · [Library Guide: Custom `StringEncryptor`](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/custom-encryptor.md)

# Custom `StringEncryptor` Bean Demo (`jasypt-spring-boot-demo-custom-encryptor`)

Demonstrates registering a custom `StringEncryptor` bean with a custom bean name (`jasypt.encryptor.bean`) when using `jasypt-spring-boot-starter`.

- **Dependency:** `jasypt-spring-boot-starter`
- **Activation:** Automatic via Spring Boot auto-configuration
- **Key Files:** [`CustomEncryptorDemoApplication.java`](src/main/java/demo/CustomEncryptorDemoApplication.java), [`application.yml`](src/main/resources/application.yml), [`encrypted.properties`](src/main/resources/encrypted.properties)

## What It Demonstrates

`application.yml` points `jasypt-spring-boot` at the custom bean name:

```yaml
jasypt:
  encryptor:
    bean: encryptorBean
```

`CustomEncryptorDemoApplication` registers `@Bean(name = "encryptorBean")` returning a configured `JasyptCompatiblePBEStringEncryptor` (`com.ulisesbocchio.jasyptspringboot.crypto`, providing algorithm, iterations, salt/IV generators, and output type directly in Java with zero `org.jasypt` dependency).

> **Note:** This sample uses legacy `PBEWithMD5AndDES` with `NoIvGenerator` purely to preserve historical test-fixture compatibility. For new applications, prefer AES-256-GCM or `PBEWITHHMACSHA512ANDAES_256`.

## Running Tests

```bash
mvn -B -ntp -pl jasypt-spring-boot-demo-custom-encryptor -am test
```

## Running the Application

```bash
mvn -f jasypt-spring-boot-demo-custom-encryptor/pom.xml spring-boot:run
```
