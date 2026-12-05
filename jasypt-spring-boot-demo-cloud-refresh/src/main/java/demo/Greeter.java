package demo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

/**
 * Created again after every refresh, so {@code @Value} is injected again.
 */
@Component
@RefreshScope
public class Greeter {

    private final String greeting;

    public Greeter(@Value("${demo.greeting}") String greeting) {
        this.greeting = greeting;
    }

    public String greeting() {
        return greeting;
    }
}
