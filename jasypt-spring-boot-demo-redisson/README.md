[← Sample Catalog](../README.md#sample-catalog) · [Library Guide: Embedded Fragments (`decrypt-embedded`)](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/custom-delimiters-and-resolvers.md#2-decrypt-embedded-enc-fragments-inside-multi-line-values-redisson-urls-json)

# Redisson Embedded YAML Fragments Demo (`jasypt-spring-boot-demo-redisson`)

Integration sample for issue [#333](https://github.com/ulisesbocchio/jasypt-spring-boot/issues/333): decrypting multiple `ENC(...)` fragments embedded inside Redisson's multi-line `spring.redis.redisson.config` YAML property using `jasypt.encryptor.property.decrypt-embedded=true`.

- **Dependency:** `jasypt-spring-boot-starter`, `redisson-spring-boot-starter`
- **Activation:** Automatic via Spring Boot auto-configuration
- **Key Files:** [`RedissonDemoApplication.java`](src/main/java/demo/RedissonDemoApplication.java), [`application.yml`](src/main/resources/application.yml), [`RedissonDemoApplicationTest.java`](src/test/java/demo/RedissonDemoApplicationTest.java)

## What It Demonstrates

- Enables `jasypt.encryptor.property.decrypt-embedded: true` so every `ENC(...)` token embedded inside the multi-line `spring.redis.redisson.config` YAML string is decrypted before Redisson parses it.
- Exercises real `RedissonAutoConfigurationV4` binding `spring.redis.redisson.config`, parsing it with Redisson's YAML parser, and creating a `RedissonClient` (with `lazyInitialization: true` so the test validates real auto-configuration without requiring a live Redis server).

## Encrypt a Fragment for This Demo

```bash
JASYPT_ENCRYPTOR_PASSWORD=password jasypt encrypt-value \
  --password-env JASYPT_ENCRYPTOR_PASSWORD \
  --value "my-redis-password"
```

Paste the resulting `ENC(...)` token directly inside `spring.redis.redisson.config` in [`application.yml`](src/main/resources/application.yml).

## Running Tests

```bash
mvn -B -ntp -pl jasypt-spring-boot-demo-redisson -am test
```

To test against a locally installed library build, pass `-Djasypt.spring.boot.version=<library-version>` as shown in the [root README](../README.md#testing-against-a-local-library-checkout).
