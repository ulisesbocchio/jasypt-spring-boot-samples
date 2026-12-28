[← Sample Catalog](../README.md#sample-catalog) · [Library Guide: PBE Encryption](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/encryption-modes.md#3-password-based-encryption-pbe)

# Programmatic `SimplePBEByteEncryptor` Demo (`jasypt-spring-boot-demo-simple-ivgenerator`)

Demonstrates configuring a custom `SimplePBEByteEncryptor` / `SimplePBEStringEncryptor` bean with `PBEWITHHMACSHA512ANDAES_256`.

- **Dependency:** `jasypt-spring-boot-starter`
- **Activation:** Automatic via Spring Boot auto-configuration + custom `@Bean("encryptorBean")`
- **Key Files:** [`SimplePBEWITHHMACSHA512ANDAES_256DemoApplication.java`](src/main/java/demo/SimplePBEWITHHMACSHA512ANDAES_256DemoApplication.java), [`application.yml`](src/main/resources/application.yml), [`encrypted.properties`](src/main/resources/encrypted.properties)

## What It Demonstrates

Instead of relying on property-driven encryptor creation, `SimplePBEWITHHMACSHA512ANDAES_256DemoApplication` defines a custom `StringEncryptor` bean wired via `jasypt.encryptor.bean: encryptorBean`:

```java
@Bean("encryptorBean")
StringEncryptor encryptorBean(Environment environment) {
    SimplePBEByteEncryptor encryptor = new SimplePBEByteEncryptor();
    encryptor.setPassword(environment.getRequiredProperty("jasypt.encryptor.password"));
    encryptor.setSaltGenerator(new RandomSaltGenerator());
    encryptor.setIterations(1000);
    encryptor.setAlgorithm("PBEWITHHMACSHA512ANDAES_256");
    return new SimplePBEStringEncryptor(encryptor);
}
```

## Running Tests

```bash
mvn -B -ntp -pl jasypt-spring-boot-demo-simple-ivgenerator -am test
```

## Running the Application

```bash
JASYPT_ENCRYPTOR_PASSWORD=password mvn -f jasypt-spring-boot-demo-simple-ivgenerator/pom.xml spring-boot:run
```

> Uses bundled synthetic demo values; the runner intentionally logs decrypted demo output for verification.
