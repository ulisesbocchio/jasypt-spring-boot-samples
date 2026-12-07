[![Java CI](https://github.com/ulisesbocchio/jasypt-spring-boot-samples/actions/workflows/test.yml/badge.svg?branch=master)](https://github.com/ulisesbocchio/jasypt-spring-boot-samples/actions/workflows/test.yml?query=branch%3Amaster)
# jasypt-spring-boot-samples
Application-level integration tests and sample apps for jasypt-spring-boot.

## Building and running the tests

The samples use Spring Boot 4.2 and Java 17 or later, and pin Jasypt Spring Boot **6.0.0** (library, starter and Maven
plugin) from Maven Central. Build and test the released integration examples with `mvn package`.
Existing ciphertext from older defaults needs the library's
[6.0 migration guide](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/jasypt-spring-boot-parent-6.0.0/README.md#upgrading-encrypted-values-to-60).

To test current development code with a sibling library checkout, build/install it first and pass its exact version:

```bash
mvn -f ../jasypt-spring-boot/pom.xml install
LIBRARY_VERSION=$(mvn -q -f ../jasypt-spring-boot/pom.xml help:evaluate -Dexpression=project.version -DforceStdout)
mvn test "-Djasypt.spring.boot.version=$LIBRARY_VERSION"
```

For another compatible release, pass its version instead. Without an override, Maven uses 6.0.0 from the root POM.
Future development samples can contain regressions requiring a newer library build:

```bash
mvn test -Djasypt.spring.boot.version=<version>
```

## CI library selection

- Samples `master` builds library `master` and tests against those locally installed artifacts.
- A branch or PR builds the same-named library branch when one exists, otherwise uses the release pinned in the POM.
- A selected branch is resolved to a commit SHA once; CI records that SHA and the version used. Network lookup failures
  fail the build instead of silently selecting another dependency.
- Library dependency builds keep unit tests enabled but skip Maven Invoker fixtures. The library's own CI runs those
  real-Maven plugin tests across Java 17, 21 and 25 on Zulu and Temurin; this repository runs the application integrations.
- CI runs for master pushes and pull requests. Use workflow dispatch for a branch without a PR, avoiding duplicate
  push and PR matrices for the same change.
