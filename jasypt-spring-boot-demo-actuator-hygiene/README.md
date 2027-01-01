# `jasypt-spring-boot-demo-actuator-hygiene`

Application-level integration sample demonstrating **`7.1+`** operational security and secret-hygiene features in a real Spring Boot web + Actuator application:

1. **Actuator `ENC(...)` Sanitization (`jasypt.encryptor.sanitize-actuator=true`, default):**
   - Boots a real embedded Tomcat servlet container with `management.endpoint.env.show-values=ALWAYS` and `management.endpoint.configprops.show-values=ALWAYS`
   - Verifies via live HTTP `GET /actuator/env` and `GET /actuator/configprops` that non-password-named `ENC(...)` properties (`demo.hygiene.stripe-dsn`), `${...}` placeholder aliases (`demo.hygiene.alias-endpoint`), and `jasypt.encryptor.*` settings are masked (`******`), while plain properties (`demo.hygiene.public-label`) remain visible and `@ConfigurationProperties` beans receive decrypted plaintext
2. **Bounded Decryption Cache Modes (`jasypt.encryptor.cache-mode`):**
   - `NONE`: zero heap retention — decrypts on every lookup
   - `TTL` (`jasypt.encryptor.cache-ttl=300ms`): caches within the TTL window and re-decrypts after expiry
3. **Cryptographic Policy Guardrails:**
   - `jasypt.encryptor.quantum-safe-only=true` + `jasypt.encryptor.gcm-min-key-bits=256` (accepts 256-bit AES-GCM, fails fast on 128-bit raw keys and classical RSA)
   - `jasypt.encryptor.asymmetric-reject-v1-hybrid=true` (blocks legacy v1 128-bit RSA hybrid envelopes, accepts authenticated v2 256-bit envelopes)

## Run Tests

```bash
mvn -B -ntp -pl jasypt-spring-boot-demo-actuator-hygiene -am test
```

## Library Documentation

- [Architecture, Spring Lifecycle & Security Tradeoffs](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/explanation/architecture-and-security.md)
- [Configuration Properties Reference](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/reference/configuration-properties.md)
