package demo;

import com.ulisesbocchio.jasyptspringboot.crypto.StringEncryptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class SecretService {

    private final StringEncryptor encryptor;
    private final String secret;
    private final String apiKey;

    /**
     * @param encryptor injected by type: it is the application's own {@link PasswordEncryptor}, not the encryptor
     *                  that jasypt-spring-boot defines
     * @param secret    encrypted in application.yml
     * @param apiKey    encrypted in the DEMO_API_KEY environment variable
     */
    public SecretService(StringEncryptor encryptor,
                         @Value("${secret.property}") String secret,
                         @Value("${demo.api-key}") String apiKey) {
        this.encryptor = encryptor;
        this.secret = secret;
        this.apiKey = apiKey;
    }

    public StringEncryptor getEncryptor() {
        return encryptor;
    }

    public String getSecret() {
        return secret;
    }

    public String getApiKey() {
        return apiKey;
    }
}
