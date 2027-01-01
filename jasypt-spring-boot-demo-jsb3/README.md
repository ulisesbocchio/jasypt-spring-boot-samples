[← Sample Catalog](../README.md#sample-catalog) · [Library Guide: JSB3 Suites, Argon2id, Key Rings & Post-Quantum ML-KEM](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/jsb3-keyring-argon2-and-pqc.md)

# JSB3 Agile Suites, Argon2id, Live Key Rings, Post-Quantum ML-KEM & Wrapped DEK Demo (`jasypt-spring-boot-demo-jsb3`)

Application-level Spring Boot 4 integration sample exercising every `jasypt-spring-boot` `7.2.x` `JSB\x03` capability with real `jasypt-spring-boot-starter` auto-configuration, `@Value` injection, and `@ConfigurationProperties` binding:

- **Dependency:** `jasypt-spring-boot-starter` (+ optional `org.bouncycastle:bcprov-jdk18on` so Post-Quantum `ML-KEM` runs seamlessly across Java 17, 21, and 25 — Java 24/25+ also supports native JEP 496 with zero extra dependencies).
- **Activation:** Automatic via Spring Boot auto-configuration.
- **Key Files:** [`Jsb3DemoApplication.java`](src/main/java/demo/Jsb3DemoApplication.java), [`DemoJsb3Properties.java`](src/main/java/demo/DemoJsb3Properties.java), [`Jsb3IntegrationDemoTest.java`](src/test/java/demo/Jsb3IntegrationDemoTest.java).

## Scenarios Verified by Integration Tests

1. **`xaes-256-gcm` + `key-id` + `quantum-safe-only=true`:** Pure-JDK 192-bit-nonce C2SP `XAES-256-GCM` with authenticated `kid` tagging and strict quantum-safe policy enforcement.
2. **`argon2id-xaes-256-gcm` (RFC 9106 pure-JDK Argon2id):** Memory-hard password derivation paired with `XAES-256-GCM` and untrusted-header DoS ceilings.
3. **Live multi-key rotation ring (`jasypt.encryptor.keys.<kid>.*` + `active-key-id`) + legacy `JSB\x02` fallback:** Decrypts old `k2025`, new `k2026`, and legacy `JSB\x02` properties simultaneously in the same Spring `Environment`, while new encryptions stamp `kid=k2026`.
4. **Post-Quantum `ml-kem-1024` & PQ/T Hybrid (`x25519-ml-kem-768`, `p384-ml-kem-1024`):** Ephemeral runtime keypairs (zero committed private keys), public-key-only encryption, private-key Spring decryption under `quantum-safe-only=true`, and zero-key CycloneDX 1.6 CBOM verification via `CiphertextInspector`.
5. **Two-tier SOPS-style `wrapped-dek` envelope encryption:** Wraps a 256-bit DEK under `p384-ml-kem-1024` so every individual property stays compact (`XAES-256-GCM`) and KEM decapsulation runs only once at startup.

## Running Tests

```bash
mvn -B -ntp -pl jasypt-spring-boot-demo-jsb3 -am test
```

## Running the Application with `xaes-256-gcm`

```bash
# Generate a fresh 256-bit key and encrypt a synthetic demo token using the jasypt CLI:
KEY=$(jasypt keygen --suite xaes-256-gcm)
TOKEN=$(jasypt encrypt-value --suite xaes-256-gcm --key-id demo-k1 --gcm-secret-key-string "$KEY" --value "synthetic-demo-token")

DEMO_API_TOKEN="$TOKEN" \
JASYPT_ENCRYPTOR_SUITE=xaes-256-gcm \
JASYPT_ENCRYPTOR_KEY_ID=demo-k1 \
JASYPT_ENCRYPTOR_GCM_SECRET_KEY_STRING="$KEY" \
JASYPT_ENCRYPTOR_QUANTUM_SAFE_ONLY=true \
  mvn -f jasypt-spring-boot-demo-jsb3/pom.xml spring-boot:run
```
