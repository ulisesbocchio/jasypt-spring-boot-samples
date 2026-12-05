# Sample App with a custom `StringEncryptor` component and secrets in environment variables

The custom encryptor of this app is a component with constructor injection instead of a `@Bean` method.
`jasypt-spring-boot` finds it by its bean name:

```java
@Component("jasyptStringEncryptor")
public class PasswordEncryptor implements StringEncryptor {

    public PasswordEncryptor(@Value("${jasypt.encryptor.password}") String password) {
        ...
    }
}
```

The encryption password and one of the encrypted values come from environment variables:

```
JASYPT_ENCRYPTOR_PASSWORD=password \
DEMO_API_KEY='ENC(qfcvVkKtrI2oKogs5KO4rlZEH8RqcQrYHgclDB/V+GwYJDTcIKZJl6N0WMiX/r5gaI8zSdMSEuWNluikV9jaug==)' \
mvn spring-boot:run
```

```
Secret from application.yml: chupacabras
API key from the DEMO_API_KEY environment variable: key-from-the-environment
Encryptor injected by type: PasswordEncryptor
```

Two things to notice:

* An encrypted environment variable makes `jasypt-spring-boot` need the encryptor very early in the startup, before
  Spring has registered its bean post-processors. The component is still created with its constructor argument
  injected.
* `SecretService` injects a `StringEncryptor` by type and gets `PasswordEncryptor`. The encryptor that
  `jasypt-spring-boot` defines itself is a fallback bean, so it does not get in the way.
