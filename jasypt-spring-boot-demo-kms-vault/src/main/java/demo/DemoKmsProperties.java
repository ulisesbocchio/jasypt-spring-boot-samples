package demo;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "demo.kms")
public class DemoKmsProperties {

    private String apiKey;
    private String rotatedSecret;

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getRotatedSecret() {
        return rotatedSecret;
    }

    public void setRotatedSecret(String rotatedSecret) {
        this.rotatedSecret = rotatedSecret;
    }
}
