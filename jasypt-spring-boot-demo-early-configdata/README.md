[← Sample Catalog](../README.md#sample-catalog) · [Library Guide: Early Wrapping & Bootstrap ConfigData Binding](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/filtering-and-proxy-mode.md#4-early-property-source-wrapping--bootstrap-configdata-binding-earlytrue)

# Early `ConfigData` Bootstrap Binding Demo (`jasypt-spring-boot-demo-early-configdata`)

Application-level Spring Boot 4 sample demonstrating `jasypt.encryptor.early=true` (`7.3.0+`), where `EarlyEncryptablePropertiesBootstrapRegistryInitializer` registers `EarlyEncryptablePropertiesBindHandler` in Spring Boot's `BootstrapRegistry` so vendor `ConfigDataLocationResolver`s (such as Nacos, Consul, or Vault) decrypt `ENC(...)` credentials **before** `ApplicationEnvironmentPreparedEvent`.

- **Dependency:** `jasypt-spring-boot-starter`
- **Key Files:** [`DemoVendorConfigDataLocationResolver.java`](src/main/java/demo/DemoVendorConfigDataLocationResolver.java), [`DemoVendorConfigDataLoader.java`](src/main/java/demo/DemoVendorConfigDataLoader.java), [`EarlyConfigDataDemoApplication.java`](src/main/java/demo/EarlyConfigDataDemoApplication.java), [`EarlyConfigDataDemoApplicationTest.java`](src/test/java/demo/EarlyConfigDataDemoApplicationTest.java).

## Scenarios Verified

1. **String, Typed (`Integer`, `Duration`), Embedded & Filtered Bootstrap Binding:** Verifies `demo.vendor.password`, `demo.vendor.port` (`8848`), `demo.vendor.timeout` (`PT30S`), and embedded `redis://user:ENC(...)@localhost:6379` (with literal `${literal}` preservation) all decrypt before `ApplicationEnvironmentPreparedEvent`, while `${excluded.secret}` stays encrypted.
2. **Live `JSB\x03` Key Ring During `ConfigData` Bootstrap:** Exercises `jasypt.encryptor.keys.<kid>.*` + `active-key-id` during early bootstrap.
3. **Default Inertness (`early=false`):** Confirms the bootstrap handler does nothing when `jasypt.encryptor.early=false`.

## Running Tests

```bash
mvn -B -ntp -pl jasypt-spring-boot-demo-early-configdata -am test
```
