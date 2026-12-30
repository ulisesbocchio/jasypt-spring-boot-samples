[← Sample Catalog](../README.md#sample-catalog) · [Library Guide: Asymmetric RSA Encryption](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/encrypt-with-asymmetric-rsa.md)

# Embedded Spring Cloud Config Server Demo (`jasypt-spring-boot-demo-cloud-config-embedded`)

Demonstrates an embedded Spring Cloud Config Server (`@EnableConfigServer`) with a composite native repository (`classpath:config`) and PEM asymmetric encryption in `bootstrap.yml`.

- **Dependency:** `jasypt-spring-boot-starter`, `spring-cloud-config-server`, `spring-cloud-starter-config`, `spring-cloud-starter-bootstrap`
- **Activation:** Automatic via Spring Boot auto-configuration
- **Key Files:** [`SimpleEmbeddedConfigServerAsymmetricDemoApplication.java`](src/main/java/demo/SimpleEmbeddedConfigServerAsymmetricDemoApplication.java), [`bootstrap.yml`](src/main/resources/bootstrap.yml), [`embedded-client-dev.yml`](src/main/resources/config/embedded-client-dev.yml), [`privatekey.pem`](src/main/resources/privatekey.pem), [`publickey.pem`](src/main/resources/publickey.pem)

## What It Demonstrates

- Runs an embedded Config Server (`spring.cloud.config.server.bootstrap: true`) serving `classpath:config/embedded-client-dev.yml`.
- Decrypts an encrypted `spring.application.name` in `bootstrap.yml` and encrypted config values using the `asymmetric` profile (`jasypt.encryptor.privateKeyFormat: PEM`, `jasypt.encryptor.private-key-location=classpath:privatekey.pem`).
- Includes an alternate `pbe` profile in `bootstrap.yml` for comparison.

## Testing Maven Plugin Encryption Against This Sample

From `jasypt-spring-boot-demo-cloud-config-embedded/`:

```bash
# Encrypt
mvn jasypt:encrypt-value \
  -Dspring.config.location="file:src/main/resources/bootstrap.yml" \
  -Djasypt.encryptor.public-key-format="PEM" \
  -Djasypt.encryptor.public-key-location="file:src/main/resources/publickey.pem" \
  -Djasypt.plugin.value="theValueYouWantToEncrypt"

# Decrypt
mvn jasypt:decrypt-value \
  -Dspring.config.location="file:src/main/resources/bootstrap.yml" \
  -Djasypt.encryptor.private-key-format="PEM" \
  -Djasypt.encryptor.private-key-location="file:src/main/resources/privatekey.pem" \
  -Djasypt.plugin.value="ENC(<ciphertext>)"
```

## Running Tests

Run the commands below from the repository root:

```bash
mvn -B -ntp -pl jasypt-spring-boot-demo-cloud-config-embedded -am test
```

## Running the Application

```bash
FOO_BAR='ENC(SkFTWVBULUhZQlJJRC1HQ00yAAAAAQAAAAAMNTVutzDXaciCSDojkKmVnPoLd33z9Z7WnWhSJ8O9v+CHiPkviEzwMEtTDnkk61KZLI76c9fT52W6B78mB9eRdiLegKBsm4IgrhEG0Ei3vNyrd/lIJLTDzqsuRlHNdWcDalhNBn2PcNo2pZ5k5vxHAi6SC3yRLnUiHmvC6dDv70IAGVZW4TsJBSr+iVt3DVMXte0747qN9OR9t4/WigL2L+SdJGnPWNhF27yNN/5EiANFEF32Uj12zQ/WH+5BcynH1WE41zBQRvMlaTfs3RDmQelMJm5KrFVVrm6iA8OQJwQtN8WvfrGXW9EfAQHV2vYnKvXfEXFiSc0KsIuH+2ahUCKdi34Gc4XtRX1kvZ0uB6KADP687kg1lBw2NzO+pcCPvyj101UCaA==)' \
mvn -f jasypt-spring-boot-demo-cloud-config-embedded/pom.xml spring-boot:run
```

> Uses bundled synthetic demo keys and values; never commit real private keys to source control.
