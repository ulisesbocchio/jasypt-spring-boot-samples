package demo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Sample Boot application that showcases how jasypt-spring-boot and logging work together:
 * <ul>
 * <li>Liquibase logs through java.util.logging. Its output stays in the application log after jasypt-spring-boot
 * resets the logging system.</li>
 * <li>{@link StartupLogInitializer} adds an appender before the application context is refreshed. The reset discards
 * it, unless the reset is switched off with {@code jasypt.encryptor.reset-logging-system=false} (profile
 * {@code keep-logging}).</li>
 * </ul>
 * For decryption a password is required. Pass it as the JASYPT_ENCRYPTOR_PASSWORD environment variable or as the
 * command line argument --jasypt.encryptor.password=password
 */
@SpringBootApplication
public class LoggingDemoApplication implements CommandLineRunner {

    private static final Logger LOG = LoggerFactory.getLogger(LoggingDemoApplication.class);

    private final JdbcTemplate jdbcTemplate;

    public LoggingDemoApplication(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public static void main(String[] args) {
        SpringApplication.run(LoggingDemoApplication.class, args);
    }

    @Override
    public void run(String... args) {
        StartupLog startupLog = StartupLog.attached();
        LOG.info("**********************************************************");
        LOG.info("People created by Liquibase: {}", jdbcTemplate.queryForObject("select count(*) from person", Long.class));
        LOG.info("Startup log still attached to the logging system: {}", startupLog != null);
        if (startupLog != null) {
            LOG.info("Lines Liquibase wrote to the startup log: {}", startupLog.getLines().stream()
                    .filter(line -> line.startsWith("liquibase."))
                    .count());
        }
        LOG.info("**********************************************************");
    }
}
