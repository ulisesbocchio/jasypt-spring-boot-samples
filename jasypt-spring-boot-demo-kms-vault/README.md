# `jasypt-spring-boot-demo-kms-vault`

Application-level integration sample demonstrating all four optional **`7.3.0+`** Cloud KMS and HashiCorp Vault Transit envelope encryption starters backed by the unified **`JSB\x03` (`0x20`)** wire format (`XAES-256-GCM` payload + authenticated header/providerId/kid/wrappedDek AAD + bounded LRU/TTL DEK cache):

1. **HashiCorp Vault Transit** (`jasypt-spring-boot-vault-transit`, zero external dependencies — pure JDK 17 `HttpClient`):
   - Direct `JSB\x03 0x20` envelope encryption against a live loopback JDK `HttpServer` (`X-Vault-Token` + `X-Vault-Namespace`)
   - Two-tier `jasypt.encryptor.wrapped-dek` mode (proving Vault Transit is called only **once** at startup to unwrap the shared DEK across multiple properties)
   - Zero-key `CiphertextInspector` + CycloneDX 1.6 CBOM generation
2. **AWS KMS** (`jasypt-spring-boot-kms-aws`):
   - Verifies `jasypt.encryptor.kms.aws.key-id` pinning and `encryption-context.*` AAD forwarding on `DecryptRequest`
3. **Google Cloud KMS** (`jasypt-spring-boot-kms-gcp`):
   - Verifies `jasypt.encryptor.kms.gcp.key-resource-name` and `additional-authenticated-data` forwarding
4. **Azure Key Vault** (`jasypt-spring-boot-kms-azure`):
   - Verifies versionless `key-identifier` + `AzureVersionedClientResolver` key rotation (decrypting both `v1` and `v2` ciphertexts in the same Spring Boot context)

All four starters are present on this module's classpath and each backs off automatically unless its own provider property prefix is configured. In real applications, add **only** the single starter matching your KMS provider.

## Run Tests

```bash
mvn -B -ntp -pl jasypt-spring-boot-demo-kms-vault -am test
```

## Library Documentation

- [Cloud KMS & HashiCorp Vault Transit Guide](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/cloud-kms-and-vault-envelopes.md)
- [Encryption Primer](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/jasypt-spring-boot-crypto/ENCRYPTION-PRIMER.md)
