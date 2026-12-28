[← Sample Catalog](../README.md#sample-catalog) · [Library Guide: Custom Detector](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/custom-delimiters-and-resolvers.md#3-custom-encryptablepropertydetector-bean)

# Custom `EncryptablePropertyDetector` Demo (`jasypt-spring-boot-demo-custom-detector`)

Demonstrates implementing a custom `EncryptablePropertyDetector` (matching an `ENC@` prefix with no suffix) and wiring it into `StandardEncryptableEnvironment`.

- **Dependency:** `jasypt-spring-boot-starter`
- **Activation:** `StandardEncryptableEnvironment.builder().detector(...)`
- **Key Files:** [`CustomDetectorDemoApplication.java`](src/main/java/demo/CustomDetectorDemoApplication.java), [`MyEncryptablePropertyDetector.java`](src/main/java/demo/MyEncryptablePropertyDetector.java), [`application.yml`](src/main/resources/application.yml), [`encrypted.properties`](src/main/resources/encrypted.properties)

## What It Demonstrates

- `MyEncryptablePropertyDetector` detects values starting with `"ENC@"` and strips that prefix in `unwrapEncryptedValue(String)`.
- `CustomDetectorDemoApplication` registers the detector early on `StandardEncryptableEnvironment`:
  ```java
  new SpringApplicationBuilder()
          .environment(StandardEncryptableEnvironment.builder()
                  .detector(new MyEncryptablePropertyDetector())
                  .build())
          .sources(CustomDetectorDemoApplication.class)
          .run(args);
  ```
- Note: For standard applications that do not need early-bootstrap decryption, exposing a `@Bean(name = "encryptablePropertyDetector")` works without a custom `Environment`.

## Running Tests

```bash
mvn -B -ntp -pl jasypt-spring-boot-demo-custom-detector -am test
```

## Running the Application

```bash
JASYPT_ENCRYPTOR_PASSWORD=password mvn -f jasypt-spring-boot-demo-custom-detector/pom.xml spring-boot:run
```

> Uses bundled synthetic demo values; the runner intentionally logs decrypted demo output for verification.
