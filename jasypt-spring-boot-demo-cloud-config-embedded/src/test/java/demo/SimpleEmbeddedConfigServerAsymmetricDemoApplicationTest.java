package demo;

import com.ulisesbocchio.jasyptspringboot.encryptor.SimpleAsymmetricConfig;
import com.ulisesbocchio.jasyptspringboot.encryptor.SimpleAsymmetricStringEncryptor;
import com.ulisesbocchio.jasyptspringboot.crypto.StringEncryptor;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junitpioneer.jupiter.SetEnvironmentVariable;
import org.junitpioneer.jupiter.SetSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;

import static com.ulisesbocchio.jasyptspringboot.util.AsymmetricCryptography.KeyFormat.PEM;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(classes = SimpleEmbeddedConfigServerAsymmetricDemoApplication.class)
@SetSystemProperty(key = "jasypt.encryptor.private-key-location", value = "classpath:privatekey.pem")
@SetSystemProperty(key = "jasypt.encryptor.public-key-location", value = "classpath:publickey.pem")
@SetEnvironmentVariable(key = "FOO_BAR", value = "ENC(SkFTWVBULUhZQlJJRC1HQ00yAAAAAQAAAAAMNTVutzDXaciCSDojkKmVnPoLd33z9Z7WnWhSJ8O9v+CHiPkviEzwMEtTDnkk61KZLI76c9fT52W6B78mB9eRdiLegKBsm4IgrhEG0Ei3vNyrd/lIJLTDzqsuRlHNdWcDalhNBn2PcNo2pZ5k5vxHAi6SC3yRLnUiHmvC6dDv70IAGVZW4TsJBSr+iVt3DVMXte0747qN9OR9t4/WigL2L+SdJGnPWNhF27yNN/5EiANFEF32Uj12zQ/WH+5BcynH1WE41zBQRvMlaTfs3RDmQelMJm5KrFVVrm6iA8OQJwQtN8WvfrGXW9EfAQHV2vYnKvXfEXFiSc0KsIuH+2ahUCKdi34Gc4XtRX1kvZ0uB6KADP687kg1lBw2NzO+pcCPvyj101UCaA==)")
public class SimpleEmbeddedConfigServerAsymmetricDemoApplicationTest {

	@Autowired
	Environment environment;


	@Test
	public void testEnvironmentProperties() {
		Assertions.assertEquals("chupacabras", environment.getProperty("secret.property"));
		Assertions.assertEquals("chupacabras", environment.getProperty("secret2.property"));
	}

	@Test
	public void encryptProperty() throws Exception {
		SimpleAsymmetricConfig config = new SimpleAsymmetricConfig();
		config.setKeyFormat(PEM);
		config.setPrivateKeyLocation("classpath:privatekey.pem");
		config.setPublicKeyLocation("classpath:publickey.pem");
		StringEncryptor encryptor = new SimpleAsymmetricStringEncryptor(config);
		String message = "embedded-client";
		String encrypted = encryptor.encrypt(message);
		System.out.printf("Encrypted message %s\n", encrypted);
		String decrypted = encryptor.decrypt(encrypted);
		Assertions.assertEquals(message, decrypted);
		System.out.println();
	}

	@Test
	public void testApplicationName() {
		Assertions.assertEquals("embedded-client", environment.getProperty("spring.application.name"));
	}

    @Test
    public void testEncryptedEnvironmentVariable() {
        assertEquals("chupacabras", environment.getProperty("FOO_BAR"));
        assertEquals("chupacabras", environment.getProperty("foo.bar"));
    }


}
