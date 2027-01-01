# Agent guide

## Scope and sources of truth
This repository is the application-level integration-test suite for `jasypt-spring-boot`. Its sample applications are test projects that exercise real user integrations: external dependencies, configuration flavors, and technologies used with the library. They also demonstrate usage, but they are not merely standalone demos. Both repositories are integral to the library's CI/CD. Preserve each sample's distinct integration coverage rather than making all modules identical.

- Read the root `pom.xml`, the target sample's POM, source, tests, and README before editing.
- Root `README.md` and `.github/workflows/test.yml` describe the build and paired-repository workflow.
- Some individual READMEs retain historical dependency examples. Use current POMs and tests for versions and executable instructions; update stale examples only when relevant.
- `CLAUDE.md` imports this file. Keep shared instructions here.
- When the sibling library checkout is available, also read `../jasypt-spring-boot/AGENTS.md` for the library's architecture, compatibility rules, security constraints, and module playbooks. Consult it before changing integration behavior or coordinating changes across both repositories. Paths in that guide are relative to the library repository.
- If the sibling checkout is absent, use the library's [AGENTS.md](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/AGENTS.md) when available, or ask for the matching library checkout. Do not assume remote guidance matches a different library version.

## Coupled repositories and CI
- Library CI (`../jasypt-spring-boot/.github/workflows/maven.yml`) always checks out this repository: it selects a same-named samples branch if available, otherwise `master`. After packaging/testing and installing the library, it runs this entire test reactor against that exact library version.
- This repository's CI (`.github/workflows/test.yml`) builds library `master` for samples `master`, and builds the matching library `support/*.x` trunk for samples `support/*.x` (`support/6.x`, `support/4.x`). Other feature/PR branches build a matching library branch if one exists, otherwise use the release in the parent POM. The branch is resolved to a commit SHA once and logged with its version. A failed network lookup is an error, not permission to silently fall back to the release.
- Tag releases on the matching trunk (e.g., `v7.0.0`, `v6.2.1`, `v5.0.0`, `v4.0.4`) so versioned sample links in `README.md` and the library docs always resolve cleanly.
- When preparing a library dependency, samples CI runs its unit tests and installs with `-Dinvoker.skip=true`. The library's own six-leg CI matrix owns the full Maven plugin Invoker coverage; samples CI must not duplicate it.
- Both workflows run Java 17, 21, and 25 on Zulu and Temurin. Use matching branch names for coordinated cross-repository changes when branches are requested.
- A passing library-only build does not establish integration compatibility. When library behavior changes, run the affected sample tests during development and the full samples reactor for broader validation against the local library.
- Treat external dependencies and differing configuration styles as deliberate test coverage. Do not replace them with mocks, homogenize configuration, disable tests, or remove integrations solely to obtain a green build.
- The library's Maven plugin Invoker tests are separate from these application integration tests. Here, the integration suite runs through `mvn test`; do not assume all integration coverage requires Maven's `integration-test` phase.

## Toolchain and dependency pairing
- Multi-module Maven build with Java release 17. CI covers Java 17, 21, and 25 on Zulu and Temurin.
- The parent targets Spring Boot `4.2.1` and Spring Cloud `2026.0.1` and pins released Jasypt Spring Boot `7.3.0`. Read the POM for current values; CI overrides `-Djasypt.spring.boot.version` automatically when paired with a matching library branch.
- All 32 sample modules use the native `com.ulisesbocchio.jasyptspringboot.crypto.*` SPI with zero `org.jasypt:jasypt` dependency and exercise `7.x` defaults (`AES-256-GCM` password mode and hardened RSA OAEP-SHA256 + strict authenticated hybrid v2), `7.2.x` `JSB\x03` agile suites (`demo-jsb3`), `7.3.x` Cloud KMS / Vault Transit (`demo-kms-vault`) and early `ConfigData` bootstrap binding (`demo-early-configdata`), `7.1+` Actuator hygiene & guardrails (`demo-actuator-hygiene`), and opt-in PBE samples (`demo-ivgenerator`, `demo-simple-ivgenerator`).
- A sibling library checkout does not automatically replace the released dependency. Install the library and pass `-Djasypt.spring.boot.version=<installed-version>`.
- Keep dependency versions managed in the parent. Do not pin a local snapshot in committed POMs merely to validate a paired change.
- Preserve the compiler's annotation-processor configuration and Surefire's `--add-opens` for `java.lang` and `java.util`: JUnit Pioneer tests modify environment variables on modern JDKs.

## Sample map
There are currently 32 modules, listed in the root POM.

- `jasypt-spring-boot-demo-simple-starter`: useful first example of starter integration and encrypted values consumed through Spring; no external database/server required.
- `jasypt-spring-boot-demo-simple`: minimal annotation-based integration.
- `jasypt-spring-boot-demo`: broader integration, including property files/YAML, configuration binding, and custom configuration.
- `jasypt-spring-boot-demo-custom-*`: detector, resolver, resolver bean, prefix/suffix, custom encryptor, GCM, and no-starter extension points.
- `jasypt-spring-boot-demo-custom-encryptor-component`: constructor-injected encryptor component, type-based injection, and encrypted environment-variable integration.
- `jasypt-spring-boot-demo-simple-asymmetric` and `jasypt-spring-boot-demo-simple-asymmetric-der`: asymmetric key formats.
- `jasypt-spring-boot-demo-ivgenerator` and `jasypt-spring-boot-demo-simple-ivgenerator`: IV generation.
- `jasypt-spring-boot-demo-jsb3`: `7.2.x` `JSB\x03` agile suites (`xaes-256-gcm`, `argon2id-xaes-256-gcm`), live `keys.<kid>.*` rotation ring + `JSB\x02` fallback, Post-Quantum `ml-kem-1024` / PQ-T hybrid (`x25519-ml-kem-768`, `p384-ml-kem-1024`), two-tier `wrapped-dek`, `quantum-safe-only`, and CycloneDX 1.6 CBOM inspection.
- `jasypt-spring-boot-demo-kms-vault`: `7.3.x` unified `JSB\x03` (`0x20`) Cloud KMS & Vault Transit starters (`vault-transit` live loopback HTTP direct + two-tier `wrapped-dek` + CBOM, `kms-aws`, `kms-gcp`, `kms-azure` versioned rotation).
- `jasypt-spring-boot-demo-early-configdata`: `7.3.x` early `ConfigData` bootstrap binding (`jasypt.encryptor.early=true`) with real `ConfigDataLocationResolver`/`Loader` decrypting vendor credentials before `ApplicationEnvironmentPreparedEvent`.
- `jasypt-spring-boot-demo-actuator-hygiene`: `7.1+` live HTTP `/actuator/env` & `/actuator/configprops` `ENC(...)` sanitization, `cache-mode=NONE`/`TTL`, `quantum-safe-only=true`, `gcm-min-key-bits=256`, and `asymmetric-reject-v1-hybrid=true`.
- `jasypt-spring-boot-demo-indirect-password` and `jasypt-spring-boot-demo-no-password`: alternate secret/configuration paths.
- `jasypt-spring-boot-demo-logging`: early logging initialization, reset behavior, and logging integration.
- `jasypt-spring-boot-demo-db-h2`: embedded H2 datasource integration.
- `jasypt-spring-boot-demo-redisson`: real Redisson Spring Boot 4 starter auto-configuration consuming multi-line `spring.redis.redisson.config` with embedded `ENC(...)` fragments (`jasypt.encryptor.property.decrypt-embedded=true`).
- `jasypt-spring-boot-demo-web`, `jasypt-spring-boot-demo-web-secure`, `jasypt-spring-boot-demo-web-secure-custom-resolver`, and `jasypt-spring-boot-demo-tomcat-ssl`: HTTP, security, and SSL integration.
- `jasypt-spring-boot-demo-cloud-config`: standalone Cloud Config workflow includes Docker Compose configuration. Read its README before launching services.
- `jasypt-spring-boot-demo-cloud-config-embedded`: separate embedded Cloud Config example.
- `jasypt-spring-boot-demo-cloud-refresh`: profile-specific passwords, real actuator refresh, external YAML updates and refresh-scoped rebinding.
- `jasypt-spring-boot-demo-cloud-kubernetes`: real Fabric8/Spring Cloud ConfigMap reload integration against an in-memory API server, through config import and legacy bootstrap.

## Build and test
Run from this repository root using an installed Maven (`mvn`).

```sh
# Tests against the released version in the POM (only for compatible samples)
mvn -B -ntp test

# Focused starter sample, including reactor prerequisites
mvn -B -ntp -pl jasypt-spring-boot-demo-simple-starter -am test

# Package sample applications
mvn -B -ntp package
```

To validate against the sibling library checkout:

```sh
mvn -B -ntp -f ../jasypt-spring-boot/pom.xml install
LIBRARY_VERSION=$(mvn -q -f ../jasypt-spring-boot/pom.xml -DforceStdout help:evaluate -Dexpression=project.version)
mvn -B -ntp test "-Djasypt.spring.boot.version=$LIBRARY_VERSION"
```

- Pass the same version override to focused test, package, and run commands when testing a locally built library.
- To run an individual sample, inspect its main class, required configuration, and README first, then use its module POM with `mvn -f <module>/pom.xml spring-boot:run`. Do not launch every sample or assume their ports are conflict-free.
- Use only bundled synthetic test data for local runs. Some runners intentionally log decrypted demo values.
- Docker is not a blanket prerequisite for unit tests. Install/start external services only when the selected workflow requires them; do not deploy Cloud Config infrastructure just to run a simple sample.
- No Maven wrapper or root `build.sh` is supplied. Do not assume formatter/linter scripts exist.

## Testing and change discipline
- Tests use JUnit 5, Spring Boot Test, AssertJ, and JUnit Pioneer where applicable. Follow existing test setup and environment-variable cleanup.
- Verify actual decrypted values through the application's Spring integration (`Environment`, `@Value`, configuration binding, or the relevant subsystem), not only standalone encryptor calls.
- Preserve coverage of starter vs annotation vs custom-environment activation, custom bean names, encryption formats, and bootstrap/logging timing.
- For a library regression, add the smallest relevant sample regression test and coordinate the implementation in the separate library repository.
- Do not assume a local sibling checkout changes dependency resolution or CI behavior; supply the local version override and follow the branch-pairing rules above.
- Development samples may contain regressions for unreleased library fixes. Use the installed sibling library/version override above; a plain `mvn test` against the last release may intentionally expose those old bugs.
- Keep credentials and key material synthetic. Never replace example fixtures with real secrets or print private keys, tokens, or real decrypted values.
- Do not weaken security examples, change encryption defaults, or rewrite encrypted fixtures merely to make a test pass without explaining the compatibility effect.
- Do not run file-mutating encryption goals against user files; use disposable fixture copies.
- Do not commit, push, publish, or start long-lived services unless requested. Stop temporary processes started for verification.
- Report exact validation commands and JDK, whether tests used the release or local library, actual failures/skips, and external-service/network blockers. Do not claim tests passed unless run.
