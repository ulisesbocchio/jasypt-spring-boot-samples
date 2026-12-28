# jasypt-spring-boot-demo-redisson

Integration sample for issue [#333](https://github.com/ulisesbocchio/jasypt-spring-boot/issues/333): decrypting
multiple `ENC(...)` fragments embedded inside Redisson's multi-line `spring.redis.redisson.config` YAML property using
`jasypt.encryptor.property.decrypt-embedded=true`.

`RedissonAutoConfigurationV4` binds `spring.redis.redisson.config`, parses it with Redisson's YAML parser, and creates
a `RedissonClient` (using `lazyInitialization: true` so the test validates real Redisson auto-configuration without
requiring a live Redis server).

Run against a locally installed library build:

```bash
mvn -B -ntp -pl jasypt-spring-boot-demo-redisson -am test -Djasypt.spring.boot.version=<library-version>
```
