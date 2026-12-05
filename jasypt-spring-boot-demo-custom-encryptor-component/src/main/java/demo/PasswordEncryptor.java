package demo;

import org.jasypt.encryption.StringEncryptor;
import org.jasypt.encryption.pbe.PooledPBEStringEncryptor;
import org.jasypt.encryption.pbe.config.SimpleStringPBEConfig;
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

    private final PooledPBEStringEncryptor delegate;

    public PasswordEncryptor(@Value("${jasypt.encryptor.password}") String password) {
        SimpleStringPBEConfig config = new SimpleStringPBEConfig();
        config.setPassword(password);
        config.setAlgorithm("PBEWITHHMACSHA512ANDAES_256");
        config.setKeyObtentionIterations("210000");
        config.setPoolSize("1");
        config.setSaltGeneratorClassName("org.jasypt.salt.RandomSaltGenerator");
        config.setIvGeneratorClassName("org.jasypt.iv.RandomIvGenerator");
        config.setStringOutputType("base64");
        this.delegate = new PooledPBEStringEncryptor();
        this.delegate.setConfig(config);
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
