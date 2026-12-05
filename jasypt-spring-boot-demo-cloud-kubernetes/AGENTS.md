# Spring Cloud Kubernetes reload integration

Follow `../AGENTS.md` and the sibling library guide referenced there.

- Keep both config-import and legacy-bootstrap test classes; they protect different source-discovery paths.
- Use the real Fabric8 client and Spring Cloud reload machinery against the in-memory API server. Do not replace them with mocked property reads or manually publish the refresh event to make the test pass.
- Preserve initial-value and post-update assertions through both the `Environment` and bound configuration properties.
- Keep polling asynchronous and bounded with Awaitility, and preserve server/client/system-property cleanup. Do not use blind sleeps or disable the reload assertions.
- These tests need no live cluster or Docker. Never point them at the user's current Kubernetes context or production credentials.
- Use only synthetic ConfigMap data and encryption credentials. The sample endpoint intentionally returns demo plaintext.
- Run this module from the samples root with `mvn -pl jasypt-spring-boot-demo-cloud-kubernetes -am test` and the installed-library version override documented in the root README.
