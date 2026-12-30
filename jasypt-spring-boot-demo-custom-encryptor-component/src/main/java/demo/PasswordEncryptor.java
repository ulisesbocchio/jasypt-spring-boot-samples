package demo;

import com.ulisesbocchio.jasyptspringboot.crypto.JasyptCompatiblePBEConfig;
import com.ulisesbocchio.jasyptspringboot.crypto.JasyptCompatiblePBEStringEncryptor;
import com.ulisesbocchio.jasyptspringboot.crypto.RandomIvGenerator;
import com.ulisesbocchio.jasyptspringboot.crypto.RandomSaltGenerator;
import com.ulisesbocchio.jasyptspringboot.crypto.StringEncryptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * The custom encryptor. jasypt-spring-boot finds it by its bean name, and it is a regular component: the password
 * is injected through the constructor.
 * <p>
 * It is created the first time an encrypted property is read. With an encrypted value in an environment variable
 * that is very early in the startup, before Spring has registered its bean post-processors.
 */
@Component("jasyptStringEncryptor")
public class PasswordEncryptor implements StringEncryptor {

    private final JasyptCompatiblePBEStringEncryptor delegate;

    public PasswordEncryptor(@Value("${jasypt.encryptor.password}") String password) {
        JasyptCompatiblePBEConfig config = new JasyptCompatiblePBEConfig();
        config.setPassword(password);
        config.setAlgorithm("PBEWITHHMACSHA512ANDAES_256");
        config.setKeyObtentionIterations(210_000);
        config.setSaltGenerator(new RandomSaltGenerator());
        config.setIvGenerator(new RandomIvGenerator());
        config.setStringOutputType("base64");
        this.delegate = new JasyptCompatiblePBEStringEncryptor(config);
    }

    @Override
    public String encrypt(String message) {
        return delegate.encrypt(message);
    }

    @Override
    public String decrypt(String encryptedMessage) {
        return delegate.decrypt(encryptedMessage);
    }
}
