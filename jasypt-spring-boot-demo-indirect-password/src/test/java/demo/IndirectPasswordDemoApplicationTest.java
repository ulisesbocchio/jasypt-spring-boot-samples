package demo;

import com.ulisesbocchio.jasyptspringboot.EncryptablePropertyResolver;
import com.ulisesbocchio.jasyptspringboot.crypto.StringEncryptor;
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
@SetSystemProperty(key = "ENCRYPTED_PASSWORD", value = "SlNCAgAJJ8B1mkeFPPRO5O9+k/uNaFlo0g9xTKErlyltF9hZOTQwccuR1Byq7ruwTeMY0qaIurmVWiocyH5M")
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
