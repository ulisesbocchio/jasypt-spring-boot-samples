package demo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/**
 * Sample Spring Boot 4 application demonstrating {@code jasypt-spring-boot} 7.2+ {@code JSB\x03} suites:
 * {@code xaes-256-gcm}, pure-JDK RFC 9106 {@code argon2id-xaes-256-gcm}, live {@code keys.<kid>.*}
 * rotation rings with legacy fallback, Post-Quantum {@code ML-KEM-1024} &amp; PQ/T hybrid KEMs,
 * SOPS-style two-tier {@code wrapped-dek}, {@code quantum-safe-only}, and zero-key CycloneDX 1.6 CBOM inspection.
 */
@SpringBootApplication
@EnableConfigurationProperties(DemoJsb3Properties.class)
public class Jsb3DemoApplication implements CommandLineRunner {

    private static final Logger LOG = LoggerFactory.getLogger(Jsb3DemoApplication.class);

    private final Environment environment;
    private final DemoJsb3Properties properties;
    private final SecretConsumer consumer;

    public Jsb3DemoApplication(Environment environment, DemoJsb3Properties properties, SecretConsumer consumer) {
        this.environment = environment;
        this.properties = properties;
        this.consumer = consumer;
    }

    public static void main(String[] args) {
        SpringApplication.run(Jsb3DemoApplication.class, args);
    }

    @Override
    public void run(String... args) {
        LOG.info("JSB3 demo started (apiToken resolved: {}, dbPassword resolved: {}, consumer token resolved: {})",
                properties.getApiToken() != null,
                properties.getDbPassword() != null,
                consumer.getApiToken() != null);
        LOG.debug("Active suite property: {}", environment.getProperty("jasypt.encryptor.suite", "default"));
    }

    @Component
    public static class SecretConsumer {

        private final String apiToken;
        private final String dbPassword;

        public SecretConsumer(
                @Value("${demo.jsb3.api-token:}") String apiToken,
                @Value("${demo.jsb3.db-password:}") String dbPassword) {
            this.apiToken = apiToken;
            this.dbPassword = dbPassword;
        }

        public String getApiToken() {
            return apiToken;
        }

        public String getDbPassword() {
            return dbPassword;
        }
    }
}
