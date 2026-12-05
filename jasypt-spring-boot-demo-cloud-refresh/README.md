# Sample App: Spring Cloud refresh with one encryptor password per profile

A Spring Boot application with `jasypt-spring-boot-starter` and Spring Cloud's `/actuator/refresh`.

- `application.yml` has an encrypted `demo.api-key` and the default encryptor password.
- `application-prepub.yml` has its own encryptor password and overrides `demo.api-key` with a value encrypted with that
  password. While the `prepub` profile is active, the value in `application.yml` cannot be decrypted, and never has to be:
  the application only ever sees the profile's value.
- `overrides.yml` is a file outside the jar (`spring.config.import`) that can change while the application runs.

`POST /actuator/refresh` makes Spring Cloud read every property of every property source to find out what changed,
including the value in `application.yml` that the profile overrides. The refresh works anyway, and encrypted values that
changed in `overrides.yml` reach `@ConfigurationProperties` and `@RefreshScope` beans decrypted.

## Try it

```bash
export DEFAULT_ENCRYPTOR_PASSWORD=password
export PREPUB_ENCRYPTOR_PASSWORD=prepub-password
mvn spring-boot:run -Dspring-boot.run.profiles=prepub
```

```bash
curl localhost:8080/demo
# {"apiKey":"prepub-api-key","greeting":"not configured","refreshScopedGreeting":"not configured"}
```

Encrypt a new greeting with the password of the active profile, put it in `overrides.yml` in the directory the
application was started from, and refresh:

```bash
mvn jasypt:encrypt-value -Djasypt.encryptor.password=prepub-password -Djasypt.plugin.value="hello"
echo 'demo.greeting: ENC(...the output of the command above...)' > overrides.yml
curl -X POST localhost:8080/actuator/refresh
curl localhost:8080/demo
# {"apiKey":"prepub-api-key","greeting":"hello","refreshScopedGreeting":"hello"}
```

`CloudRefreshDemoApplicationTest` does the same.

## Supported and tested cases

The test starts a real HTTP server with the `prepub` profile and verifies:

- The active profile's encrypted API key is decrypted using that profile's password.
- `POST /actuator/refresh` succeeds even though a lower-priority, overridden value was encrypted with the other password.
- Updating an external imported YAML file changes the decrypted value observed through both `@ConfigurationProperties`
  and a `@RefreshScope` bean.
- A second update and refresh replaces the first value rather than retaining stale cached plaintext.

The test uses a temporary file and synthetic values, and clears its system-property configuration afterwards.
Run against a compatible installed library with the version override in the [root README](../README.md).
The exposed demo endpoints return synthetic plaintext for verification; do not deploy this configuration with real secrets.
