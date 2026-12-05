package demo;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Bound from the {@code demo-config} ConfigMap, and bound again when Spring Cloud Kubernetes reloads it.
 */
@ConfigurationProperties("demo")
public class DemoProperties {

    private String secret;

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }
}
