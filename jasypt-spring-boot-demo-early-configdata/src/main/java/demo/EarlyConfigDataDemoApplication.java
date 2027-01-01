package demo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.core.env.Environment;

/**
 * Sample Spring Boot 4 application demonstrating {@code jasypt.encryptor.early=true} decrypting
 * {@code ConfigData} bootstrap properties (String, Integer, Duration, embedded YAML/DSN, and
 * {@code JSB\x03} live key rings) before {@code ApplicationEnvironmentPreparedEvent}.
 */
@SpringBootApplication
public class EarlyConfigDataDemoApplication implements CommandLineRunner {

    private static final Logger LOG = LoggerFactory.getLogger(EarlyConfigDataDemoApplication.class);

    private final Environment environment;

    public EarlyConfigDataDemoApplication(Environment environment) {
        this.environment = environment;
    }

    public static void main(String[] args) {
        SpringApplication.run(EarlyConfigDataDemoApplication.class, args);
    }

    @Override
    public void run(String... args) {
        LOG.info("Early ConfigData demo started (loaded password present: {}, port: {})",
                environment.getProperty("demo.vendor.loaded.password") != null,
                environment.getProperty("demo.vendor.loaded.port"));
    }
}
