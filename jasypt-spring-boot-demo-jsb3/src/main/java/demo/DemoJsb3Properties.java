package demo;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Bound configuration properties exercising {@code JSB\x03} decryption across
 * {@code @ConfigurationProperties} binding.
 */
@ConfigurationProperties(prefix = "demo.jsb3")
public class DemoJsb3Properties {

    private String apiToken;
    private String dbPassword;
    private String legacySecret;

    public String getApiToken() {
        return apiToken;
    }

    public void setApiToken(String apiToken) {
        this.apiToken = apiToken;
    }

    public String getDbPassword() {
        return dbPassword;
    }

    public void setDbPassword(String dbPassword) {
        this.dbPassword = dbPassword;
    }

    public String getLegacySecret() {
        return legacySecret;
    }

    public void setLegacySecret(String legacySecret) {
        this.legacySecret = legacySecret;
    }
}
