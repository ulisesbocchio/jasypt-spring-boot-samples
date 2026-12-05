package demo;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Rebound by Spring Cloud on every refresh.
 */
@ConfigurationProperties("demo")
public class DemoProperties {

    private String apiKey;
    private String greeting;

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getGreeting() {
        return greeting;
    }

    public void setGreeting(String greeting) {
        this.greeting = greeting;
    }
}
