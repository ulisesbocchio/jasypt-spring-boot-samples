package demo;

import com.ulisesbocchio.jasyptspringboot.EncryptablePropertyResolver;
import org.jasypt.encryption.StringEncryptor;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junitpioneer.jupiter.SetSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.env.RandomValuePropertySource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.test.context.ContextConfiguration;

import java.util.Objects;

@SetSystemProperty(key = "jasypt.encryptor.password", value = "password")
@SetSystemProperty(key = "ENCRYPTED_PASSWORD", value = "F/xAJJoYoOflMG5qaLJ+W/2gXvnHRYYQQQGKgLCM9dVWStT4KY0I5J8scSY0mpzg")
@SpringBootTest(classes = IndirectPasswordDemoApplication.class)
//@ContextConfiguration(loader = CustomEnvironmentContextLoader.class)
public class IndirectPasswordDemoApplicationTest {

    @Autowired
    ConfigurableEnvironment environment;

    @Autowired
    MyService service;

    @Autowired
    EncryptablePropertyResolver resolver;

    @Autowired
    StringEncryptor encryptor;


    @Test
    public void testStringEncryptorIsPresent() {
        Assertions.assertNotNull(encryptor, "StringEncryptor should be present");
    }

    @Test
    public void testEnvironmentProperties() {
        Assertions.assertEquals("chupacabras", environment.getProperty("secret.property"));
        Assertions.assertEquals("chupacabras", environment.getProperty("secret2.property"));
    }

	@Test
	public void testIndirectPropertiesDirectly() {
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
    public void testSkipRandomPropertySource() {
        Assertions.assertEquals(Objects.requireNonNull(environment.getPropertySources().get("random")).getClass(), RandomValuePropertySource.class);
    }

}
