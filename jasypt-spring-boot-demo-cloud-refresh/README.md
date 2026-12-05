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
