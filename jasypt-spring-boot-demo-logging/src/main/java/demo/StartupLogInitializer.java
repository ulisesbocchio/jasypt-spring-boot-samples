package demo;

import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * Customizes logging early: Spring Boot has initialized the logging system by now, the application context has not
 * been refreshed yet. Registered in META-INF/spring.factories.
 */
public class StartupLogInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    @Override
    public void initialize(ConfigurableApplicationContext applicationContext) {
        StartupLog.attach();
    }
}
