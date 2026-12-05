# Sample Web App using `jasypt-spring-boot` dependency

## Encryptable Property Sources enabled by:

In `SampleTomcatSslApplication`:

```xml
    @SpringBootApplication
    @EnableEncryptableProperties
    public class SampleTomcatSslApplication extends SpringBootServletInitializer {
        ...
    }

```
The `@EnableEncryptableProperties` annotation enables encryptable properties across the entire Spring Environment.
This app is a Web app with an Embedded tomcat container.

## Proxied property sources

`SampleWebApplicationProxyPropertySourcesTest` starts the same app with `jasypt.encryptor.proxy-property-sources=true`.
With that setting each `PropertySource` keeps its own class and is proxied to decrypt, where the default replaces it with
a wrapper. Use it when something in your app depends on the class of a `PropertySource`.
