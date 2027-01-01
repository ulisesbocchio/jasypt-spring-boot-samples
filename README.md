<div align="center">

# jasypt-spring-boot-samples

**Executable sample applications & application-level integration test suite for [`jasypt-spring-boot`](https://github.com/ulisesbocchio/jasypt-spring-boot).**

[![Java CI](https://github.com/ulisesbocchio/jasypt-spring-boot-samples/actions/workflows/test.yml/badge.svg)](https://github.com/ulisesbocchio/jasypt-spring-boot-samples/actions/workflows/test.yml)
[![Library Version](https://img.shields.io/badge/jasypt--spring--boot-7.3.0-blue?style=flat-square)](https://github.com/ulisesbocchio/jasypt-spring-boot/releases)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2-6DB33F?style=flat-square&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-17%20%7C%2021%20%7C%2025-ED8B00?style=flat-square)](https://adoptium.net/)
[![Samples](https://img.shields.io/badge/Modules-32-informational?style=flat-square)](#sample-catalog)

[Quick Start](#quick-start) · [Version Compatibility & Branches](#version-compatibility--branches) · [Sample Catalog](#sample-catalog) · [Testing Against Local Library](#testing-against-a-local-library-checkout) · [CI & Branch Pairing](#ci--branch-pairing) · [Main Library Docs](#main-library-documentation)

**Samples & Library Docs by Version:** **`7.3.x` *(current)*** · [`6.2.x` Samples](https://github.com/ulisesbocchio/jasypt-spring-boot-samples/tree/support/6.x) ([Docs](https://github.com/ulisesbocchio/jasypt-spring-boot/tree/support/6.x)) · [`5.0.x` Samples](https://github.com/ulisesbocchio/jasypt-spring-boot-samples/tree/v5.0.0) ([Docs](https://github.com/ulisesbocchio/jasypt-spring-boot/tree/jasypt-spring-boot-parent-5.0.0)) · [`4.0.x` (Boot 3) Samples](https://github.com/ulisesbocchio/jasypt-spring-boot-samples/tree/support/4.x) ([Docs](https://github.com/ulisesbocchio/jasypt-spring-boot/tree/support/4.x))

</div>

---

This repository contains **32 runnable Spring Boot sample applications** that demonstrate real-world usage of [`jasypt-spring-boot`](https://github.com/ulisesbocchio/jasypt-spring-boot) and serve as its application-level integration test suite across Java 17, 21, and 25.

## Table of Contents

- [Quick Start](#quick-start)
- [Version Compatibility & Branches](#version-compatibility--branches)
- [Choosing a Sample](#choosing-a-sample)
- [Sample Catalog](#sample-catalog)
  - [Getting Started & Core Integration](#getting-started--core-integration)
  - [Encryption Modes (AES-GCM, Asymmetric RSA & PBE)](#encryption-modes-aes-gcm-asymmetric-rsa--pbe)
  - [Custom SPIs, Detectors, Resolvers & Delimiters](#custom-spis-detectors-resolvers--delimiters)
  - [Spring Cloud, Kubernetes & Runtime Refresh](#spring-cloud-kubernetes--runtime-refresh)
  - [Web, Security, Database, Caching & Logging](#web-security-database-caching--logging)
- [Testing Against a Local Library Checkout](#testing-against-a-local-library-checkout)
- [CI & Branch Pairing](#ci--branch-pairing)
- [Main Library Documentation](#main-library-documentation)

---

## Quick Start

**Prerequisites:** Java 17+ and Maven 3.9+. Docker is **not** required to run the Maven test suite (only the standalone `demo-cloud-config` Docker Compose workflow uses Docker).

### Run the full 32-module integration suite

```bash
git clone https://github.com/ulisesbocchio/jasypt-spring-boot-samples.git
cd jasypt-spring-boot-samples
mvn -B -ntp test
```

By default, the parent [`pom.xml`](pom.xml) tests against the released `jasypt-spring-boot` version (`7.3.0`).

### Run a single sample's tests

```bash
mvn -B -ntp -pl jasypt-spring-boot-demo-simple-starter -am test
```

### Run an individual sample application

Inspect the sample's `README.md` first for required environment variables or profiles, then launch it with `spring-boot:run`:

```bash
JASYPT_ENCRYPTOR_PASSWORD=password mvn -f jasypt-spring-boot-demo-simple-starter/pom.xml spring-boot:run
```

> **Note:** Sample applications use bundled synthetic demo secrets and some runners/endpoints intentionally log or return decrypted demo values for verification. Never put real credentials into sample fixtures or deploy demo endpoints as-is.

---

## Version Compatibility & Branches

Each major `jasypt-spring-boot` line has its own samples branch and release tags so you can always browse and run examples matching your Spring Boot and library version:

| `jasypt-spring-boot` | Spring Boot | Samples Trunk / Tag | Library Docs | Notes |
|---|---|---|---|---|
| **`7.3.x`** *(current)* | `4.0+` (`4.2.1`) | [`master`](https://github.com/ulisesbocchio/jasypt-spring-boot-samples/tree/master) | [7.x Docs](https://github.com/ulisesbocchio/jasypt-spring-boot/tree/master/docs/README.md) | Zero `org.jasypt:jasypt`, `JSB\x03` (`XAES-256-GCM`, `Argon2id`, `ML-KEM`/PQ-T Hybrid, Cloud KMS & Vault Transit, live key rings, `wrapped-dek`), early `ConfigData` bootstrap binding, Actuator hygiene |
| **`6.2.x`** *(maintenance)* | `4.0+` (`4.2.0`) | [`support/6.x`](https://github.com/ulisesbocchio/jasypt-spring-boot-samples/tree/support/6.x) · [`v6.2.1`](https://github.com/ulisesbocchio/jasypt-spring-boot-samples/tree/v6.2.1) | [6.2.x Docs](https://github.com/ulisesbocchio/jasypt-spring-boot/tree/support/6.x/docs/README.md) | Bridge line with `6.x` PBE defaults + legacy `org.jasypt` SPI |
| `5.0.x` *(superseded)* | `4.0+` (`4.2.0`) | [`v5.0.0`](https://github.com/ulisesbocchio/jasypt-spring-boot-samples/tree/v5.0.0) | [5.0.0 Docs](https://github.com/ulisesbocchio/jasypt-spring-boot/tree/jasypt-spring-boot-parent-5.0.0) | Initial Spring Boot 4 release |
| **`4.0.x`** *(Boot 3 maintenance)* | `3.5.x` | [`support/4.x`](https://github.com/ulisesbocchio/jasypt-spring-boot-samples/tree/support/4.x) · [`v4.0.4`](https://github.com/ulisesbocchio/jasypt-spring-boot-samples/tree/v4.0.4) | [4.0.x Docs](https://github.com/ulisesbocchio/jasypt-spring-boot/tree/support/4.x) | Maintenance line for Spring Boot 3 |

---

## Choosing a Sample

| If you want to… | Start here |
|---|---|
| Add `jasypt-spring-boot-starter` with minimal boilerplate | [`jasypt-spring-boot-demo-simple-starter`](jasypt-spring-boot-demo-simple-starter/README.md) |
| Use `JSB\x03` (`XAES-256-GCM`, `Argon2id`, live key rings, Post-Quantum `ML-KEM` / PQ-T hybrid, or `wrapped-dek`) | [`jasypt-spring-boot-demo-jsb3`](jasypt-spring-boot-demo-jsb3/README.md) |
| Use Cloud KMS (AWS, GCP, Azure) or HashiCorp Vault Transit envelope encryption | [`jasypt-spring-boot-demo-kms-vault`](jasypt-spring-boot-demo-kms-vault/README.md) |
| Decrypt `spring.config.import` vendor credentials before `ApplicationEnvironmentPreparedEvent` (`jasypt.encryptor.early=true`) | [`jasypt-spring-boot-demo-early-configdata`](jasypt-spring-boot-demo-early-configdata/README.md) |
| Verify Actuator `ENC(...)` sanitization, `cache-mode=NONE`/`TTL`, and `quantum-safe-only` guardrails | [`jasypt-spring-boot-demo-actuator-hygiene`](jasypt-spring-boot-demo-actuator-hygiene/README.md) |
| Use authenticated **AES-256-GCM** (key file, inline key, password, or pre-5.0 migration) | [`jasypt-spring-boot-demo-custom-encryptor-gcm`](jasypt-spring-boot-demo-custom-encryptor-gcm/README.md) |
| Use **RSA asymmetric** public/private keys (PEM or DER) | [`jasypt-spring-boot-demo-simple-asymmetric`](jasypt-spring-boot-demo-simple-asymmetric/README.md) · [`-der`](jasypt-spring-boot-demo-simple-asymmetric-der/README.md) |
| Wire a custom `StringEncryptor`, detector, resolver, or custom delimiters | [`jasypt-spring-boot-demo-custom-encryptor-component`](jasypt-spring-boot-demo-custom-encryptor-component/README.md) · [`-prefix-suffix`](jasypt-spring-boot-demo-custom-prefix-suffix/README.md) |
| Refresh encrypted secrets at runtime with Spring Cloud or Kubernetes | [`jasypt-spring-boot-demo-cloud-refresh`](jasypt-spring-boot-demo-cloud-refresh/README.md) · [`-cloud-kubernetes`](jasypt-spring-boot-demo-cloud-kubernetes/README.md) |
| Decrypt embedded `ENC(...)` fragments inside multi-line YAML (e.g. Redisson) | [`jasypt-spring-boot-demo-redisson`](jasypt-spring-boot-demo-redisson/README.md) |

---

## Sample Catalog

### Getting Started & Core Integration

| Sample | Dependency | What It Demonstrates | Library Guide |
|---|---|---|---|
| [`jasypt-spring-boot-demo-simple-starter`](jasypt-spring-boot-demo-simple-starter/README.md) | `jasypt-spring-boot-starter` | Minimal zero-annotation starter setup with `application.yml` and `@PropertySource`. | [Getting Started](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/integration-modes.md#1-spring-boot-starter-recommended) |
| [`jasypt-spring-boot-demo-simple`](jasypt-spring-boot-demo-simple/README.md) | `jasypt-spring-boot` | `@EnableEncryptableProperties`, `@EncryptablePropertySources`, nested placeholders, and a second app using `StandardEncryptableEnvironment` with `skipPropertySourceClasses`. | [Getting Started](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/integration-modes.md#2-enableencryptableproperties-without-starter) |
| [`jasypt-spring-boot-demo`](jasypt-spring-boot-demo/README.md) | `jasypt-spring-boot` | Broad integration combining `@EnableEncryptableProperties`, `@PropertySource`, `@EncryptablePropertySource` (properties + YAML), `@ConfigurationProperties`, XML `@ImportResource`, `@Value`, and a custom `encryptorBean`. | [Getting Started](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/integration-modes.md) |
| [`jasypt-spring-boot-demo-indirect-password`](jasypt-spring-boot-demo-indirect-password/README.md) | `jasypt-spring-boot` | Indirect password indirection (`jasypt.encryptor.password=${custom.encryptor.password}`), nested `${ENV:ENC(...)}` placeholders, `exclude-names` filtering, and `skip-property-sources`. | [Customization](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/filtering-and-proxy-mode.md#1-filter-by-property-name-or-source-name) |
| [`jasypt-spring-boot-demo-no-password`](jasypt-spring-boot-demo-no-password/README.md) | `jasypt-spring-boot` | Clean startup with `StandardEncryptableEnvironment` and no `jasypt.encryptor.password` configured when no `ENC(...)` properties exist. | [Getting Started](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/encrypt-with-pbe-password.md#1-prepare-your-master-password) |
| [`jasypt-spring-boot-demo-early-configdata`](jasypt-spring-boot-demo-early-configdata/README.md) | `jasypt-spring-boot-starter` | Opt-in early `ConfigData` bootstrap binding (`jasypt.encryptor.early=true`) decrypting vendor `spring.config.import` credentials (typed `Integer`/`Duration`, embedded fragments, alias placeholders, `JSB\x03` key rings) before `ApplicationEnvironmentPreparedEvent`. | [Early ConfigData Binding](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/filtering-and-proxy-mode.md#4-early-configdata-bootstrap-binding-jasyptencryptorearlytrue) |

### Encryption Modes (AES-GCM, Asymmetric RSA & PBE)

| Sample | Dependency | What It Demonstrates | Library Guide |
|---|---|---|---|
| [`jasypt-spring-boot-demo-jsb3`](jasypt-spring-boot-demo-jsb3/README.md) | `jasypt-spring-boot-starter` | `JSB\x03` agile suites (`xaes-256-gcm`, RFC 9106 `argon2id-xaes-256-gcm`), live `keys.<kid>.*` rotation rings with `JSB\x02` fallback, Post-Quantum `ml-kem-1024` & PQ/T hybrid (`x25519-ml-kem-768`, `p384-ml-kem-1024`), two-tier `wrapped-dek`, `quantum-safe-only`, and CycloneDX 1.6 CBOM inspection. | [JSB3, Argon2id & Post-Quantum ML-KEM](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/jsb3-keyring-argon2-and-pqc.md) |
| [`jasypt-spring-boot-demo-kms-vault`](jasypt-spring-boot-demo-kms-vault/README.md) | `jasypt-spring-boot-vault-transit`, `kms-aws`, `kms-gcp`, `kms-azure` | Unified `JSB\x03` (`0x20`) Cloud KMS & HashiCorp Vault Transit envelope encryption: live loopback HTTP Vault Transit (direct + two-tier `wrapped-dek` + CBOM), AWS KMS `key-id`/`encryption-context`, GCP KMS AAD, and Azure Key Vault versioned rotation. | [Cloud KMS & Vault Transit](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/cloud-kms-and-vault-envelopes.md) |
| [`jasypt-spring-boot-demo-custom-encryptor-gcm`](jasypt-spring-boot-demo-custom-encryptor-gcm/README.md) | `jasypt-spring-boot-starter` | Six AES-256-GCM profiles: custom `SimpleGCMStringEncryptor` bean, key file location, inline Base64 key, password with random salt, password with custom salt, and pre-5.0 legacy decryption. | [AES-256-GCM](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/encrypt-with-aes-gcm-key.md) |
| [`jasypt-spring-boot-demo-simple-asymmetric`](jasypt-spring-boot-demo-simple-asymmetric/README.md) | `jasypt-spring-boot-starter` | RSA asymmetric decryption with PEM keys, tested across camelCase, kebab-case, snake_case, and environment-variable property bindings. | [Asymmetric RSA](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/encrypt-with-asymmetric-rsa.md) |
| [`jasypt-spring-boot-demo-simple-asymmetric-der`](jasypt-spring-boot-demo-simple-asymmetric-der/README.md) | `jasypt-spring-boot-starter` | RSA asymmetric decryption using binary DER keys (`private_key.der` / `public_key.der`). | [Asymmetric RSA](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/encrypt-with-asymmetric-rsa.md) |
| [`jasypt-spring-boot-demo-ivgenerator`](jasypt-spring-boot-demo-ivgenerator/README.md) | `jasypt-spring-boot-starter` | Property-driven `PBEWITHHMACSHA512ANDAES_256` with `RandomIvGenerator` and custom `refreshed-event-classes`. | [PBE Encryption](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/encrypt-with-pbe-password.md) |
| [`jasypt-spring-boot-demo-simple-ivgenerator`](jasypt-spring-boot-demo-simple-ivgenerator/README.md) | `jasypt-spring-boot-starter` | Programmatic `SimplePBEByteEncryptor` + `SimplePBEStringEncryptor` bean configured for `PBEWITHHMACSHA512ANDAES_256`. | [PBE Encryption](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/encrypt-with-pbe-password.md) |

### Custom SPIs, Detectors, Resolvers & Delimiters

| Sample | Dependency | What It Demonstrates | Library Guide |
|---|---|---|---|
| [`jasypt-spring-boot-demo-custom-encryptor`](jasypt-spring-boot-demo-custom-encryptor/README.md) | `jasypt-spring-boot-starter` | Custom `StringEncryptor` `@Bean("encryptorBean")` selected via `jasypt.encryptor.bean`. | [Custom Encryptor](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/custom-encryptor.md) |
| [`jasypt-spring-boot-demo-custom-encryptor-no-starter`](jasypt-spring-boot-demo-custom-encryptor-no-starter/README.md) | `jasypt-spring-boot` | Same custom `StringEncryptor` `@Bean("encryptorBean")` paired with `@EnableEncryptableProperties` (without starter auto-configuration). | [Custom Encryptor](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/custom-encryptor.md) |
| [`jasypt-spring-boot-demo-custom-encryptor-component`](jasypt-spring-boot-demo-custom-encryptor-component/README.md) | `jasypt-spring-boot-starter` | `@Component("jasyptStringEncryptor")` with constructor `@Value` injection, type-based `StringEncryptor` injection, and encrypted environment variables. | [Early-Lifecycle Rules](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/custom-encryptor.md#4-key-early-lifecycle-rules) |
| [`jasypt-spring-boot-demo-custom-prefix-suffix`](jasypt-spring-boot-demo-custom-prefix-suffix/README.md) | `jasypt-spring-boot-starter` | Custom `ENC@[` and `]` delimiters via `jasypt.encryptor.property.prefix` / `suffix`, verified with both starter and `StandardEncryptableEnvironment`. | [Custom Prefix & Suffix](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/custom-delimiters-and-resolvers.md#1-custom-prefix--suffix-eg-enc) |
| [`jasypt-spring-boot-demo-custom-detector`](jasypt-spring-boot-demo-custom-detector/README.md) | `jasypt-spring-boot-starter` | Custom `EncryptablePropertyDetector` (`ENC@` prefix) wired into `StandardEncryptableEnvironment`. | [Custom Detector](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/custom-delimiters-and-resolvers.md#3-custom-encryptablepropertydetector-bean) |
| [`jasypt-spring-boot-demo-custom-resolver`](jasypt-spring-boot-demo-custom-resolver/README.md) | `jasypt-spring-boot` | Custom `EncryptablePropertyResolver` (`{cipher}` prefix) wired programmatically via `StandardEncryptableEnvironment.builder().resolver(...)`. | [Custom Resolver](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/custom-delimiters-and-resolvers.md#4-custom-encryptablepropertyresolver-bean) |
| [`jasypt-spring-boot-demo-custom-resolver-bean`](jasypt-spring-boot-demo-custom-resolver-bean/README.md) | `jasypt-spring-boot-starter` | Custom `EncryptablePropertyResolver` `@Bean("encryptablePropertyResolver")` (`{cipherr}` prefix) with `include-names` filtering and `RefreshScopeRefreshedEvent`. | [Custom Resolver](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/custom-delimiters-and-resolvers.md#4-custom-encryptablepropertyresolver-bean) |

### Spring Cloud, Kubernetes & Runtime Refresh

| Sample | Dependency | What It Demonstrates | Library Guide |
|---|---|---|---|
| [`jasypt-spring-boot-demo-cloud-config`](jasypt-spring-boot-demo-cloud-config/README.md) | `jasypt-spring-boot` | Spring Cloud Config client with `META-INF/spring.factories` bootstrap hookup, encrypted config-server URI, and Docker Compose setup. | [Runtime Refresh](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/spring-cloud-and-kubernetes-refresh.md) |
| [`jasypt-spring-boot-demo-cloud-config-embedded`](jasypt-spring-boot-demo-cloud-config-embedded/README.md) | `jasypt-spring-boot-starter` | Embedded `@EnableConfigServer` (composite native repository) with PEM asymmetric (and optional PBE) profiles in `bootstrap.yml`. | [Asymmetric RSA](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/encrypt-with-asymmetric-rsa.md) |
| [`jasypt-spring-boot-demo-cloud-refresh`](jasypt-spring-boot-demo-cloud-refresh/README.md) | `jasypt-spring-boot-starter` | Profile-specific encryptor passwords, `POST /actuator/refresh`, external imported `overrides.yml`, and `@ConfigurationProperties` / `@RefreshScope` rebinding. | [Runtime Refresh](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/spring-cloud-and-kubernetes-refresh.md) |
| [`jasypt-spring-boot-demo-cloud-kubernetes`](jasypt-spring-boot-demo-cloud-kubernetes/README.md) | `jasypt-spring-boot-starter` | Spring Cloud Kubernetes ConfigMap polling & reload via `spring.config.import: "kubernetes:"` and legacy bootstrap, tested against Fabric8's in-memory API server. | [Runtime Refresh](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/spring-cloud-and-kubernetes-refresh.md) |

### Web, Security, Database, Caching & Logging

| Sample | Dependency | What It Demonstrates | Library Guide |
|---|---|---|---|
| [`jasypt-spring-boot-demo-web`](jasypt-spring-boot-demo-web/README.md) | `jasypt-spring-boot-starter` | Embedded Tomcat web app with `/` and `POST /encrypt` endpoints, plus `jasypt.encryptor.proxy-property-sources=true` verification. | [Proxy vs Wrapper Mode](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/filtering-and-proxy-mode.md#3-preserve-concrete-propertysource-classes-proxy-property-sources) |
| [`jasypt-spring-boot-demo-web-secure`](jasypt-spring-boot-demo-web-secure/README.md) | `jasypt-spring-boot-starter` | Spring Security (`@EnableWebSecurity` + `InMemoryUserDetailsManager`) alongside encrypted application properties. | [Getting Started](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/integration-modes.md) |
| [`jasypt-spring-boot-demo-web-secure-custom-resolver`](jasypt-spring-boot-demo-web-secure-custom-resolver/README.md) | `jasypt-spring-boot-starter` | Spring Security combined with a custom `EncryptablePropertyResolver` bean. | [Custom Resolver](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/custom-delimiters-and-resolvers.md#4-custom-encryptablepropertyresolver-bean) |
| [`jasypt-spring-boot-demo-tomcat-ssl`](jasypt-spring-boot-demo-tomcat-ssl/README.md) | `jasypt-spring-boot` | HTTPS Tomcat (`8443`, `sample.jks`) using `StandardEncryptableServletEnvironment`, `SpringBootServletInitializer`, and a `DefaultLazyEncryptor` bean. | [Custom Environment](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/integration-modes.md#4-standardencryptableenvironment-earliest-bootstrap--logback) |
| [`jasypt-spring-boot-demo-db-h2`](jasypt-spring-boot-demo-db-h2/README.md) | `jasypt-spring-boot` | Spring Data JPA + H2 database connecting with an encrypted `spring.datasource.password` and nested encrypted URL placeholders. | [Getting Started](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/integration-modes.md#1-spring-boot-starter-recommended) |
| [`jasypt-spring-boot-demo-redisson`](jasypt-spring-boot-demo-redisson/README.md) | `jasypt-spring-boot-starter` | Real Redisson Spring Boot 4 starter auto-configuration with multiple `ENC(...)` fragments embedded inside multi-line `spring.redis.redisson.config` (`decrypt-embedded=true`). | [Embedded Fragments](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/custom-delimiters-and-resolvers.md#2-decrypt-embedded-enc-fragments-inside-multi-line-values-redisson-urls-json) |
| [`jasypt-spring-boot-demo-logging`](jasypt-spring-boot-demo-logging/README.md) | `jasypt-spring-boot-starter` | Logging system reset (`jasypt.encryptor.reset-logging-system`), `java.util.logging`/Liquibase bridge preservation, and early `StartupLogInitializer` behavior. | [Logging System Reset](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/logging-and-native-image.md#1-logging-system-reset-reset-logging-system) |
| [`jasypt-spring-boot-demo-actuator-hygiene`](jasypt-spring-boot-demo-actuator-hygiene/README.md) | `jasypt-spring-boot-starter` | Live HTTP `/actuator/env` & `/actuator/configprops` `ENC(...)`/alias sanitization under `show-values=ALWAYS`, `cache-mode=NONE`/`TTL`, `quantum-safe-only=true`, `gcm-min-key-bits=256`, and `asymmetric-reject-v1-hybrid=true`. | [Architecture & Security](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/explanation/architecture-and-security.md) |

---

## Testing Against a Local Library Checkout

A sibling `../jasypt-spring-boot` checkout does not automatically override the released dependency pinned in [`pom.xml`](pom.xml). Install your local library build first, then pass its version via `-Djasypt.spring.boot.version`:

```bash
mvn -B -ntp -f ../jasypt-spring-boot/pom.xml install -Dinvoker.skip=true
LIBRARY_VERSION=$(mvn -q -f ../jasypt-spring-boot/pom.xml -DforceStdout help:evaluate -Dexpression=project.version)
mvn -B -ntp test "-Djasypt.spring.boot.version=$LIBRARY_VERSION"
```

Pass the same `-Djasypt.spring.boot.version=$LIBRARY_VERSION` argument when running a single module (`-pl <module> -am test`) or launching a sample with `spring-boot:run`.

---

## CI & Branch Pairing

Both `jasypt-spring-boot` and `jasypt-spring-boot-samples` run Java 17, 21, and 25 on Zulu and Temurin (`.github/workflows/test.yml`):

| Trigger in `jasypt-spring-boot-samples` | Library Version Tested by CI |
|---|---|
| Push to `master` or `support/*.x` | Checks out and builds the matching `jasypt-spring-boot` trunk (`master` or `support/*.x`; fails if lookup fails). |
| PR or branch with a same-named branch in `jasypt-spring-boot` | Checks out and builds that **matching library branch** (use matching branch names for coordinated cross-repo changes). |
| PR or branch with no matching library branch | Uses `<jasypt.spring.boot.version>` pinned in [`pom.xml`](pom.xml). |

Conversely, `jasypt-spring-boot`'s own CI always checks out `jasypt-spring-boot-samples` (matching branch if present, otherwise `master`) and runs this entire 32-module reactor against the freshly built library.

---

## Main Library Documentation

- [Library README & 60-Second Quick Start](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/README.md)
- [5-Minute Tutorial: Your First Encrypted App](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/tutorials/first-encrypted-app.md)
- [Install the `jasypt` CLI (Homebrew, `install.sh` + SHA-256, Maven Central, JBang)](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/install-cli.md)
- **Encryption Mode Guides:** [AES-256-GCM Key](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/encrypt-with-aes-gcm-key.md) · [AES-256-GCM Password](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/encrypt-with-aes-gcm-password.md) · [Asymmetric RSA & Hybrid](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/encrypt-with-asymmetric-rsa.md) · [PBE Password](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/encrypt-with-pbe-password.md)
- [Full Diátaxis Documentation Index](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/README.md) · [Configuration Properties Reference](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/reference/configuration-properties.md) · [Upgrading to `7.0.0`](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/migration/upgrading-to-7.0.md)
