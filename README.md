[![Java CI](https://github.com/ulisesbocchio/jasypt-spring-boot-samples/actions/workflows/test.yml/badge.svg?branch=master)](https://github.com/ulisesbocchio/jasypt-spring-boot-samples/actions/workflows/test.yml?query=branch%3Amaster)
# jasypt-spring-boot-samples
Sample apps using jasypt-spring-boot

## Building and running the tests

The samples use Spring Boot 4.2 and Java 17 or later. They depend on the `jasypt-spring-boot` release set in the
`jasypt.spring.boot.version` property of the root `pom.xml`, which Maven resolves from Maven Central:

```bash
mvn test
```

To run the samples against another version of the library, such as a snapshot installed locally from a checkout of
the [library](https://github.com/ulisesbocchio/jasypt-spring-boot) with `mvn install -DskipTests`, pass it on the command line:

```bash
mvn test -Djasypt.spring.boot.version=<version>
```
