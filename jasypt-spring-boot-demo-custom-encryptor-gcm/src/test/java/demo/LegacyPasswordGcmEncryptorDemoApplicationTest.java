package demo;

import com.ulisesbocchio.jasyptspringboot.crypto.StringEncryptor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.ConfigurableEnvironment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = LegacyPasswordGcmEncryptorDemoApplication.class, properties = {"spring.profiles.active=legacy"})
public class LegacyPasswordGcmEncryptorDemoApplicationTest {

    @Autowired
    ConfigurableEnvironment environment;

    @Autowired
    StringEncryptor encryptor;

    @Test
    public void testValueEncryptedBeforeVersion5IsRead() {
        assertEquals("This is the secret message... BOOHOOO!", environment.getProperty("secret.property"));
    }

    @Test
    public void testNewValuesAreWrittenInTheCurrentFormat() {
        String encrypted = encryptor.encrypt("a new secret");
        // "JSB" followed by the format version, see the AES-GCM section of the jasypt-spring-boot README
        assertTrue(encrypted.startsWith("SlNCA"), encrypted);
        assertEquals("a new secret", encryptor.decrypt(encrypted));
    }
}
