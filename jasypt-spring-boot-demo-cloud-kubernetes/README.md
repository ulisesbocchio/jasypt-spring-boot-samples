[← Sample Catalog](../README.md#sample-catalog) · [Library Guide: Runtime Refresh & Cache Invalidation](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/customization.md#cache-invalidation--runtime-refresh-spring-cloud--kubernetes)

# Spring Cloud Kubernetes ConfigMap Reload Demo (`jasypt-spring-boot-demo-cloud-kubernetes`)

A Spring Boot application with `jasypt-spring-boot-starter` and `spring-cloud-starter-kubernetes-fabric8-config`, demonstrating encrypted values stored in a Kubernetes ConfigMap and reloaded automatically on change.

- **Dependency:** `jasypt-spring-boot-starter`, `spring-boot-starter-web`, `spring-boot-starter-actuator`, `spring-cloud-starter-kubernetes-fabric8-config`
- **Activation:** Automatic via Spring Boot auto-configuration
- **Key Files:** [`KubernetesDemoApplication.java`](src/main/java/demo/KubernetesDemoApplication.java), [`DemoProperties.java`](src/main/java/demo/DemoProperties.java), [`DemoController.java`](src/main/java/demo/DemoController.java), [`application.yml`](src/main/resources/application.yml)

## How It Works

The ConfigMap `demo-config` holds `demo.secret` as an encrypted value. The application reads the ConfigMap through `spring.config.import: "kubernetes:"` with polling reload enabled (`spring.cloud.kubernetes.reload`, strategy `refresh`). When the ConfigMap changes, Spring Cloud Kubernetes detects the change, refreshes the context, and the application observes the new decrypted value.

```yaml
apiVersion: v1
kind: ConfigMap
metadata:
  name: demo-config
data:
  demo.secret: ENC(...)
```

The encryptor password comes from `JASYPT_ENCRYPTOR_PASSWORD`. Encrypt a value with:

```bash
mvn -f jasypt-spring-boot-demo-cloud-kubernetes/pom.xml jasypt:encrypt-value \
  -Djasypt.encryptor.password=<password> \
  -Djasypt.plugin.value="the secret"
```

`GET /secret` returns the decrypted value the application currently holds.

## Supported and Tested Cases

The tests require **no live cluster or Docker**: they run the application against the in-memory Kubernetes API server of Fabric8's `kubernetes-server-mock`, update the ConfigMap, and wait for polling to reload and decrypt the new value:

- **`KubernetesDemoApplicationTest`:** Modern `spring.config.import: "kubernetes:"` mode.
- **`LegacyBootstrapKubernetesDemoApplicationTest`:** Legacy bootstrap context (`spring.cloud.bootstrap.enabled=true` and `bootstrap.yml`, configured under `src/test/resources`).

Both verify the initial and updated ConfigMap values through `Environment` and `@ConfigurationProperties`. Keep this test boundary distinct from validation of a particular cluster's authentication or deployment configuration.

## Running Tests

```bash
mvn -B -ntp -pl jasypt-spring-boot-demo-cloud-kubernetes -am test
```

> `GET /secret` deliberately exposes the synthetic demo value for verification; do not expose real secrets through it. Run against a locally installed library build using the version override in the [root README](../README.md#testing-against-a-local-library-checkout).
