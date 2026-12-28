[← Sample Catalog](../README.md#sample-catalog) · [Library Guide: Filtering Properties](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/filtering-and-proxy-mode.md#1-filter-by-property-name-or-source-name)

# Indirect Password Demo (`jasypt-spring-boot-demo-indirect-password`)

Demonstrates supplying `jasypt.encryptor.password` indirectly through another placeholder property while excluding `jasypt.encryptor.*` from decryption filtering.

- **Dependency:** `jasypt-spring-boot`
- **Activation:** `@EnableEncryptableProperties` + `@EncryptablePropertySources`
- **Key Files:** [`IndirectPasswordDemoApplication.java`](src/main/java/demo/IndirectPasswordDemoApplication.java), [`application2.properties`](src/main/resources/application2.properties), [`application.yml`](src/main/resources/application.yml), [`encrypted.properties`](src/main/resources/encrypted.properties)

## What It Demonstrates

- **Indirect encryptor password (`application2.properties`):**
  ```properties
  jasypt.encryptor.property.filter.exclude-names=jasypt\\.encryptor\\..*
  jasypt.encryptor.password=${custom.encryptor.password}
  ```
- **Nested & fallback placeholders (`encrypted.properties`, `application.yml`):** Resolves encrypted defaults inside placeholders like `${SOME_ENV_VARIABLE:ENC(...)}` and URLs combining plaintext and encrypted properties (`https://${user2}:${defaultPassword2}@...`).
- **Skipping property sources:** Configures `jasypt.encryptor.skip-property-sources: org.springframework.boot.env.RandomValuePropertySource`.
- **Optional resources:** Loads a missing property file cleanly with `ignoreResourceNotFound = true`.

## Running Tests

```bash
mvn -B -ntp -pl jasypt-spring-boot-demo-indirect-password -am test
```

## Running the Application

```bash
mvn -f jasypt-spring-boot-demo-indirect-password/pom.xml spring-boot:run
```

> `IndirectPasswordDemoApplication.main` sets synthetic demo system properties (`custom.encryptor.password`, `ENCRYPTED_PASSWORD`) and logs decrypted demo output for verification.
