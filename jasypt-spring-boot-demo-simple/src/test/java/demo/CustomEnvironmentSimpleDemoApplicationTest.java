package demo;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junitpioneer.jupiter.SetEnvironmentVariable;
import org.junitpioneer.jupiter.SetSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.test.context.ContextConfiguration;

@SetSystemProperty(key = "jasypt.encryptor.password", value = "password")
@SetEnvironmentVariable(key = "FOO_BAR", value = "ENC(SlNCAgAJJ8B8sgG4s+R/ldOU4Z4hRTjxjd0XScNfLfQFmctFC/tCJgRi+Xf0yZg9tlmmnAUk+qkCl4JvFPHi)")
@SetSystemProperty(key = "ENCRYPTED_PASSWORD", value = "SlNCAgAJJ8B1mkeFPPRO5O9+k/uNaFlo0g9xTKErlyltF9hZOTQwccuR1Byq7ruwTeMY0qaIurmVWiocyH5M")
@SpringBootTest(classes = CustomEnvironmentSimpleDemoApplication.class)
@ContextConfiguration(loader = CustomEnvironmentContextLoader.class)
public class CustomEnvironmentSimpleDemoApplicationTest {

    @Autowired
    ConfigurableEnvironment environment;

    @Autowired
    MyService service;


    @Test
    public void testEnvironmentProperties() {
        Assertions.assertEquals("chupacabras", environment.getProperty("secret.property"));
        Assertions.assertEquals("chupacabras", environment.getProperty("secret2.property"));
    }

    @Test
    public void testIndirectProperties() {
        Assertions.assertEquals("chupacabras", environment.getProperty("indirect.secret.property"));
        Assertions.assertEquals("chupacabras", environment.getProperty("indirect.secret.property2"));
        Assertions.assertEquals("https://uli:chupacabras@localhost:30000", environment.getProperty("endpoint"));
    }

    @Test
    public void testServiceProperties() {
        Assertions.assertEquals("chupacabras", service.getSecret());
        Assertions.assertEquals("chupacabras", service.getSecret2());
    }

    @Test
    public void testEncryptedEnvironmentVariable() {
        Assertions.assertEquals("chupacabras", environment.getProperty("FOO_BAR"));
        Assertions.assertEquals("chupacabras", environment.getProperty("foo.bar"));
    }

}
