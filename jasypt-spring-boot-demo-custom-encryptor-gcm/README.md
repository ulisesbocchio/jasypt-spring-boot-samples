[← Sample Catalog](../README.md#sample-catalog) · [Library Guide: Authenticated AES-256-GCM](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/encrypt-with-aes-gcm-key.md)

# AES-256-GCM Encryptor Demo (`jasypt-spring-boot-demo-custom-encryptor-gcm`)

Demonstrates every way of configuring authenticated AES-256-GCM encryption, with one application and profile in [`application.yml`](src/main/resources/application.yml) per key strategy.

- **Dependency:** `jasypt-spring-boot-starter`
- **Activation:** Automatic via Spring Boot auto-configuration (plus custom bean in default profile)
- **Key Files:** [`application.yml`](src/main/resources/application.yml), [`CustomGcmEncryptorDemoApplication.java`](src/main/java/demo/CustomGcmEncryptorDemoApplication.java)

## Profiles & Applications

| Application | Profile | Key Strategy |
|---|---|---|
| [`CustomGcmEncryptorDemoApplication`](src/main/java/demo/CustomGcmEncryptorDemoApplication.java) | *(default)* | Custom `SimpleGCMStringEncryptor` bean reading the key from `secret_key.b64` |
| [`LocationGcmEncryptorDemoApplication`](src/main/java/demo/LocationGcmEncryptorDemoApplication.java) | `location` | `jasypt.encryptor.gcm-secret-key-location` |
| [`InlineGcmEncryptorDemoApplication`](src/main/java/demo/InlineGcmEncryptorDemoApplication.java) | `inline` | `jasypt.encryptor.gcm-secret-key-string` |
| [`NoSaltPasswordGcmEncryptorDemoApplication`](src/main/java/demo/NoSaltPasswordGcmEncryptorDemoApplication.java) | `nosalt` | `jasypt.encryptor.gcm-secret-key-password` only (encryptor generates a random salt) |
| [`PasswordGcmEncryptorDemoApplication`](src/main/java/demo/PasswordGcmEncryptorDemoApplication.java) | `password` | `jasypt.encryptor.gcm-secret-key-password` with a custom salt in `gcm-secret-key-salt` |
| [`LegacyPasswordGcmEncryptorDemoApplication`](src/main/java/demo/LegacyPasswordGcmEncryptorDemoApplication.java) | `legacy` | Value encrypted before version 5.0, read with `jasypt.encryptor.gcm-legacy-decryption: true` |

## Password Mode Since Version 5.0

Values encrypted with a password start with `SlNCA` (`JSB` plus a format version in Base64). They carry the salt and the number of iterations their key was derived with, so the password is all that is needed to read them. By default, the key is derived with `600000` iterations of PBKDF2 with HMAC-SHA256 and a random salt.

## Values Encrypted Before Version 5.0

Earlier versions derived the key with `1000` iterations and, when no salt was configured, with an all-zero salt ([CVE-2026-9370](https://github.com/ulisesbocchio/jasypt-spring-boot/issues/431)), and stored neither in the value. The `legacy` profile shows how to keep reading such a value: keep the settings it was encrypted with and add `jasypt.encryptor.gcm-legacy-decryption: true`. New values are written in the current format either way.

This setting is meant for the migration window while re-encrypting. The values of the `nosalt` and `password` profiles were produced from the old ones with the Maven plugin:

```bash
mvn jasypt:upgrade -Djasypt.plugin.path="file:src/main/resources/application.properties" \
    -Djasypt.encryptor.gcm-secret-key-password="sumbudrule"
```

Add `-Djasypt.encryptor.gcm-secret-key-salt=...` if the values were encrypted with a salt.

## Encrypt a Value for This Demo

```bash
# Key-file profile (location)
jasypt encrypt-value \
  --gcm-secret-key-location file:jasypt-spring-boot-demo-custom-encryptor-gcm/src/main/resources/secret_key.b64 \
  --value "chupacabras"

# Password profile (nosalt — random salt embedded in ciphertext)
JASYPT_GCM_PASSWORD=sumbudrule jasypt encrypt-value \
  --gcm-secret-key-password-env JASYPT_GCM_PASSWORD \
  --value "chupacabras"
```

## Running Tests

```bash
mvn -B -ntp -pl jasypt-spring-boot-demo-custom-encryptor-gcm -am test
```
