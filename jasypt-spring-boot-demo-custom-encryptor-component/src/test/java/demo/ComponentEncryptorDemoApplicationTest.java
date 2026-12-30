package demo;

import com.ulisesbocchio.jasyptspringboot.crypto.StringEncryptor;
import org.junit.jupiter.api.Test;
import org.junitpioneer.jupiter.SetEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;

import static org.assertj.core.api.Assertions.assertThat;

@SetEnvironmentVariable(key = "JASYPT_ENCRYPTOR_PASSWORD", value = "password")
@SetEnvironmentVariable(key = "DEMO_API_KEY",
        value = "ENC(qfcvVkKtrI2oKogs5KO4rlZEH8RqcQrYHgclDB/V+GwYJDTcIKZJl6N0WMiX/r5gaI8zSdMSEuWNluikV9jaug==)")
@SpringBootTest(classes = ComponentEncryptorDemoApplication.class)
public class ComponentEncryptorDemoApplicationTest {

    @Autowired
    Environment environment;

    @Autowired
    SecretService service;

    @Autowired
    StringEncryptor encryptor;

    @Test
    public void encryptedPropertiesAreDecrypted() {
        assertThat(environment.getProperty("secret.property")).isEqualTo("chupacabras");
        assertThat(service.getSecret()).isEqualTo("chupacabras");
    }

    @Test
    public void encryptedEnvironmentVariableIsDecrypted() {
        assertThat(environment.getProperty("DEMO_API_KEY")).isEqualTo("key-from-the-environment");
        assertThat(environment.getProperty("demo.api-key")).isEqualTo("key-from-the-environment");
        assertThat(service.getApiKey()).isEqualTo("key-from-the-environment");
    }

    @Test
    public void encryptorInjectedByTypeIsTheComponent() {
        assertThat(encryptor).isInstanceOf(PasswordEncryptor.class);
        assertThat(service.getEncryptor()).isSameAs(encryptor);
        assertThat(encryptor.decrypt(encryptor.encrypt("round trip"))).isEqualTo("round trip");
    }
}
