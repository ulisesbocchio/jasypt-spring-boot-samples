# Sample App with Custom AES 256-GCM `StringEncryptor`

One application per way of providing the AES-GCM key, each with its own profile in `application.yml`:

| Application                                  | Profile    | Key                                                                                          |
|----------------------------------------------|------------|----------------------------------------------------------------------------------------------|
| `CustomGcmEncryptorDemoApplication`          | (default)  | Custom `SimpleGCMStringEncryptor` bean reading the key from `secret_key.b64`                  |
| `LocationGcmEncryptorDemoApplication`        | `location` | `jasypt.encryptor.gcm-secret-key-location`                                                   |
| `InlineGcmEncryptorDemoApplication`          | `inline`   | `jasypt.encryptor.gcm-secret-key-string`                                                     |
| `NoSaltPasswordGcmEncryptorDemoApplication`  | `nosalt`   | `jasypt.encryptor.gcm-secret-key-password` only. The encryptor generates a random salt       |
| `PasswordGcmEncryptorDemoApplication`        | `password` | `jasypt.encryptor.gcm-secret-key-password` with a salt of your own in `gcm-secret-key-salt`  |
| `LegacyPasswordGcmEncryptorDemoApplication`  | `legacy`   | A value encrypted before version 5.0, read with `jasypt.encryptor.gcm-legacy-decryption`     |

## Password mode since version 5.0

Values encrypted with a password start with `SlNCA` (`JSB` plus a format version in base64). They carry the salt and
the number of iterations their key was derived with, so the password is all that is needed to read them. By default
the key is derived with 600000 iterations of PBKDF2 with HMAC-SHA256 and a random salt.

## Values encrypted before version 5.0

Earlier versions derived the key with 1000 iterations and, when no salt was configured, with an all-zero salt
([CVE-2026-9370](https://github.com/ulisesbocchio/jasypt-spring-boot/issues/431)), and stored neither in the value.
The `legacy` profile shows how to keep reading such a value: keep the settings it was encrypted with and add
`jasypt.encryptor.gcm-legacy-decryption: true`. New values are written in the current format either way.

The setting is meant for the time it takes to re-encrypt. The values of the `nosalt` and `password` profiles were
produced from the old ones with the Maven plugin:

```bash
mvn jasypt:upgrade -Djasypt.plugin.path="file:src/main/resources/application.properties" \
    -Djasypt.encryptor.gcm-secret-key-password="sumbudrule"
```

Add `-Djasypt.encryptor.gcm-secret-key-salt=...` if the values were encrypted with a salt.
