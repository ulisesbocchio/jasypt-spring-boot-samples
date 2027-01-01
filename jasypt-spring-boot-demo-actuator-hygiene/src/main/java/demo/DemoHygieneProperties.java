package demo;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "demo.hygiene")
public class DemoHygieneProperties {

    /**
     * Intentionally not named password, secret, or token to prove Jasypt's Actuator sanitizer masks
     * any property backed by {@code ENC(...)} regardless of name.
     */
    private String stripeDsn;
    private String aliasEndpoint;
    private String publicLabel;

    public String getStripeDsn() {
        return stripeDsn;
    }

    public void setStripeDsn(String stripeDsn) {
        this.stripeDsn = stripeDsn;
    }

    public String getAliasEndpoint() {
        return aliasEndpoint;
    }

    public void setAliasEndpoint(String aliasEndpoint) {
        this.aliasEndpoint = aliasEndpoint;
    }

    public String getPublicLabel() {
        return publicLabel;
    }

    public void setPublicLabel(String publicLabel) {
        this.publicLabel = publicLabel;
    }
}
