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
@SetEnvironmentVariable(key = "FOO_BAR", value = "ENC(M9OZRFfnHGz7T6E3U3c2SYiMTo4Nhtx2plhW+jAOf0vygjDyeNT7oCU0FxzaXLFb)")
@SetSystemProperty(key = "ENCRYPTED_PASSWORD", value = "F/xAJJoYoOflMG5qaLJ+W/2gXvnHRYYQQQGKgLCM9dVWStT4KY0I5J8scSY0mpzg")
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
