# Sample App: encrypted properties in a Kubernetes ConfigMap, reloaded by Spring Cloud Kubernetes

A Spring Boot application with `jasypt-spring-boot-starter` and `spring-cloud-starter-kubernetes-fabric8-config`.

The ConfigMap `demo-config` holds `demo.secret` as an encrypted value. The application reads the ConfigMap through
`spring.config.import: "kubernetes:"` and has reload switched on (`spring.cloud.kubernetes.reload`, polling, strategy
`refresh`). When the ConfigMap changes, Spring Cloud Kubernetes notices, refreshes the application, and the application
sees the new value decrypted.

```yaml
apiVersion: v1
kind: ConfigMap
metadata:
  name: demo-config
data:
  demo.secret: ENC(...)
```

The encryptor password comes from the `JASYPT_ENCRYPTOR_PASSWORD` environment variable. Encrypt a value with:

```bash
mvn jasypt:encrypt-value -Djasypt.encryptor.password=<password> -Djasypt.plugin.value="the secret"
```

`GET /secret` returns the decrypted value the application currently has.

## Tests

The tests need no cluster: they run the application against the in-memory Kubernetes API server of fabric8's
`kubernetes-server-mock`, change the ConfigMap, and wait for the application to pick the new value up.

- `KubernetesDemoApplicationTest`: the configuration above.
- `LegacyBootstrapKubernetesDemoApplicationTest`: the same for applications that still read the ConfigMap through the
  legacy bootstrap context (`spring.cloud.bootstrap.enabled=true` and a `bootstrap.yml`). The configuration for this mode
  is in `src/test/resources`.

## Supported and tested cases

Both test classes verify the initial encrypted ConfigMap value through the `Environment` and `@ConfigurationProperties`,
then replace that ConfigMap and wait for Spring Cloud Kubernetes polling to reload and decrypt the new value.

This exercises the real Fabric8 client, Spring Cloud configuration loading and reload behavior against its in-memory HTTP
API server, without requiring a live cluster or Docker. Keep this test boundary distinct from validation of a particular
cluster's authentication or deployment configuration.

Run against a compatible installed library with the version override in the [root README](../README.md).
`GET /secret` deliberately exposes the synthetic demo value for verification; do not expose real secrets through it.
