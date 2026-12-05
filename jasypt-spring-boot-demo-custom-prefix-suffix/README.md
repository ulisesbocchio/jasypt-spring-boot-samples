# Sample App with Custom `jasypt.encryptor.property.prefix` and `jasypt.encryptor.property.suffix`

## Custom property prefix/suffix:

In `application.yml`:

```YAML
    jasypt:
      encryptor:
        property:
          prefix: "ENC@["
          suffix: "]"
```
This configuration basically looks for the provided `prefix` and `suffix`.
The properties in the `YAML` and `properties` resources that are encrypted thereby start with `"ENC@[` and end with `"]"`.

## Custom Environment

This app also showcases early initialization property encryption with a custom `Environment`:

```java
        new SpringApplicationBuilder()
                .environment(new StandardEncryptableEnvironment())
                .sources(CustomPrefixSuffixDemoApplication.class).run(args);
```

The custom environment reads the `prefix` and `suffix` from `application.yml` too, with or without an active profile
(`CustomPrefixSuffixCustomEnvironmentTest` starts the app both ways). Environment variables
are the exception: Spring Boot reads them before it loads `application.yml`, so to have an encrypted environment variable
decrypted by a custom environment, set the prefix and suffix as system properties, command line arguments or environment
variables, or pass the detector to the environment:

```java
        StandardEncryptableEnvironment.builder().detector(new DefaultPropertyDetector("ENC@[", "]")).build()
```

**This is not required in most scenarios**
