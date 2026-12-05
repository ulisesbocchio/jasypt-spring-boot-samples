[![Java CI](https://github.com/ulisesbocchio/jasypt-spring-boot-samples/actions/workflows/test.yml/badge.svg?branch=master)](https://github.com/ulisesbocchio/jasypt-spring-boot-samples/actions/workflows/test.yml?query=branch%3Amaster)
# jasypt-spring-boot-samples
Sample apps using jasypt-spring-boot

## Building and running the tests

The samples use Spring Boot 4.2 and Java 17 or later. They depend on the `jasypt-spring-boot` version set in the
`jasypt.spring.boot.version` property of the root `pom.xml`, which is the snapshot built from the
[library's](https://github.com/ulisesbocchio/jasypt-spring-boot) `master` branch. Snapshots are not published, so
install the library locally first:

```bash
# in a checkout of jasypt-spring-boot
mvn install -DskipTests

# in this repository
mvn test
```

To run the samples against another version of the library, pass it on the command line:

```bash
mvn test -Djasypt.spring.boot.version=<version>
```
