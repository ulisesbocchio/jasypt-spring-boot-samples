# Spring Cloud refresh integration

Follow `../AGENTS.md` and the sibling library guide referenced there.

- Keep `CloudRefreshDemoApplicationTest` and the supported cases in `README.md` together.
- Preserve real HTTP calls to `/actuator/refresh`, active-profile configuration with a different password, and external YAML replacement. Do not substitute a direct cache-clear call or use one password everywhere.
- Preserve assertions on both bound properties and the refresh-scoped bean across repeated updates.
- Keep fixture files temporary and clean up system properties. Never rewrite a developer's configuration or use real secrets; the endpoints expose demo plaintext.
- Run this module from the samples root with `mvn -pl jasypt-spring-boot-demo-cloud-refresh -am test` and the installed-library version override documented in the root README.
