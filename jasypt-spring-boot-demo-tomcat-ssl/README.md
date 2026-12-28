[← Sample Catalog](../README.md#sample-catalog) · [Library Guide: Custom Environment](https://github.com/ulisesbocchio/jasypt-spring-boot/blob/master/docs/how-to/integration-modes.md#4-standardencryptableenvironment-earliest-bootstrap--logback)

# Tomcat HTTPS / SSL Demo (`jasypt-spring-boot-demo-tomcat-ssl`)

Demonstrates a Spring Boot HTTPS web application (`SpringBootServletInitializer` + Tomcat on port `8443`) using `StandardEncryptableServletEnvironment` and `jasypt-spring-boot` without the starter jar.

- **Dependency:** `jasypt-spring-boot`, `spring-boot-starter-web`, `spring-boot-starter-tomcat`
- **Activation:** `StandardEncryptableServletEnvironment.builder().build()`
- **Key Files:** [`SampleTomcatSslApplication.java`](src/main/java/sample/tomcat/SampleTomcatSslApplication.java), [`SampleController.java`](src/main/java/sample/tomcat/web/SampleController.java), [`JasyptController.java`](src/main/java/sample/tomcat/web/JasyptController.java), [`application.properties`](src/main/resources/application.properties), [`sample.jks`](src/main/resources/sample.jks)

## What It Demonstrates

- Configures `StandardEncryptableServletEnvironment` in both `main(...)` and `SpringBootServletInitializer.configure(...)` so encrypted properties are available for early servlet container startup and WAR deployment:
  ```java
  new SpringApplicationBuilder()
          .environment(StandardEncryptableServletEnvironment.builder().build())
          .sources(SampleTomcatSslApplication.class)
          .run(args);
  ```
- Exposes a `DefaultLazyEncryptor` bean (`myStringEncryptor`) injected into `JasyptController`.
- Serves HTTPS on port `8443` using the synthetic demo keystore [`sample.jks`](src/main/resources/sample.jks).

## Running Tests

```bash
mvn -B -ntp -pl jasypt-spring-boot-demo-tomcat-ssl -am test
```

## Running the Application

```bash
JASYPT_ENCRYPTOR_PASSWORD=password mvn -f jasypt-spring-boot-demo-tomcat-ssl/pom.xml spring-boot:run
```

> Uses a bundled synthetic self-signed keystore and demo credentials; never reuse demo keystores or endpoints in production.
