[← Sample Catalog](../README.md#sample-catalog) · [Library Guide: Custom Prefix & Suffix](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/custom-delimiters-and-resolvers.md#1-custom-prefix--suffix-eg-enc)

# Custom Prefix & Suffix Demo (`jasypt-spring-boot-demo-custom-prefix-suffix`)

Demonstrates customizing the encrypted property delimiters (`ENC@[` and `]`) via configuration properties and verifying them with both starter auto-configuration and `StandardEncryptableEnvironment`.

- **Dependency:** `jasypt-spring-boot-starter`
- **Activation:** Automatic via Spring Boot auto-configuration (and `StandardEncryptableEnvironment` in `CustomPrefixSuffixCustomEnvironmentTest`)
- **Key Files:** [`CustomPrefixSuffixDemoApplication.java`](src/main/java/demo/CustomPrefixSuffixDemoApplication.java), [`application.yml`](src/main/resources/application.yml), [`encrypted.properties`](src/main/resources/encrypted.properties)

## What It Demonstrates

`application.yml` overrides the default `ENC(...)` wrapper:

```yaml
jasypt:
  encryptor:
    property:
      prefix: "ENC@["
      suffix: "]"
```

Properties in `application.yml` and `encrypted.properties` therefore use `ENC@[...]` instead of `ENC(...)`.

### Custom Environment Note

`StandardEncryptableEnvironment` also reads `prefix` and `suffix` from `application.yml`, with or without an active profile (`CustomPrefixSuffixCustomEnvironmentTest` covers both). Environment variables are the exception: Spring Boot reads them before loading `application.yml`, so to decrypt an encrypted environment variable in a custom environment, pass `prefix` and `suffix` as system properties, command-line arguments, or environment variables — or configure the detector explicitly:

```java
StandardEncryptableEnvironment.builder()
        .detector(new DefaultPropertyDetector("ENC@[", "]"))
        .build();
```

## Encrypt a Value for This Demo

```bash
JASYPT_ENCRYPTOR_PASSWORD=password jasypt encrypt-value \
  --password-env JASYPT_ENCRYPTOR_PASSWORD \
  --encrypt-prefix "ENC@[" --encrypt-suffix "]" \
  --value "chupacabras"
# ENC@[...]
```

## Running Tests

```bash
mvn -B -ntp -pl jasypt-spring-boot-demo-custom-prefix-suffix -am test
```

## Running the Application

```bash
JASYPT_ENCRYPTOR_PASSWORD=password mvn -f jasypt-spring-boot-demo-custom-prefix-suffix/pom.xml spring-boot:run
```

> Uses bundled synthetic demo values; the runner intentionally logs decrypted demo output for verification.
