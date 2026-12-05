package demo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Sample Boot application whose custom encryptor is a component, {@link PasswordEncryptor}, that gets the
 * encryption password through its constructor. Both the password and one of the encrypted values come from
 * environment variables:
 * <pre>
 * JASYPT_ENCRYPTOR_PASSWORD=password
 * DEMO_API_KEY='ENC(qfcvVkKtrI2oKogs5KO4rlZEH8RqcQrYHgclDB/V+GwYJDTcIKZJl6N0WMiX/r5gaI8zSdMSEuWNluikV9jaug==)'
 * </pre>
 */
@SpringBootApplication
public class ComponentEncryptorDemoApplication implements CommandLineRunner {

    private static final Logger LOG = LoggerFactory.getLogger(ComponentEncryptorDemoApplication.class);

    private final SecretService secretService;

    public ComponentEncryptorDemoApplication(SecretService secretService) {
        this.secretService = secretService;
    }

    public static void main(String[] args) {
        SpringApplication.run(ComponentEncryptorDemoApplication.class, args);
    }

    @Override
    public void run(String... args) {
        LOG.info("**********************************************************");
        LOG.info("Secret from application.yml: {}", secretService.getSecret());
        LOG.info("API key from the DEMO_API_KEY environment variable: {}", secretService.getApiKey());
        LOG.info("Encryptor injected by type: {}", secretService.getEncryptor().getClass().getSimpleName());
        LOG.info("**********************************************************");
    }
}
