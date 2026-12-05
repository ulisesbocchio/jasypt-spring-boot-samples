package demo;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junitpioneer.jupiter.SetSystemProperty;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(OutputCaptureExtension.class)
@SetSystemProperty(key = "jasypt.encryptor.password", value = "password")
public class LoggingDemoApplicationTest {

    /**
     * A console line written by one of Liquibase's loggers, for example
     * {@code ... INFO 1234 --- [demo-logging] [main] liquibase.changelog : Reading from PUBLIC.DATABASECHANGELOG}
     */
    private static final Pattern LIQUIBASE_CONSOLE_LINE = Pattern.compile("\\sliquibase\\.[\\w.]+\\s+: ");

    private ConfigurableApplicationContext context;

    @AfterEach
    public void close() {
        if (context != null) {
            context.close();
        }
    }

    @Test
    public void liquibaseOutputIsLoggedAfterTheLoggingSystemIsReset(CapturedOutput output) {
        context = new SpringApplicationBuilder(LoggingDemoApplication.class).run();

        assertThat(context.getEnvironment().getProperty("spring.datasource.password")).isEqualTo("chupacabras");
        assertThat(peopleCreatedByLiquibase()).isEqualTo(1L);
        assertThat(liquibaseConsoleLines(output)).isNotEmpty();
        // The reset that lets encrypted properties work in the logging configuration discards early customizations
        assertThat(StartupLog.attached()).isNull();
    }

    @Test
    public void earlyLoggingCustomizationSurvivesWhenTheResetIsSwitchedOff(CapturedOutput output) {
        context = new SpringApplicationBuilder(LoggingDemoApplication.class)
                .profiles("keep-logging")
                .run();

        assertThat(context.getEnvironment().getProperty("jasypt.encryptor.reset-logging-system")).isEqualTo("false");
        assertThat(context.getEnvironment().getProperty("spring.datasource.password")).isEqualTo("chupacabras");
        assertThat(peopleCreatedByLiquibase()).isEqualTo(1L);
        assertThat(liquibaseConsoleLines(output)).isNotEmpty();
        assertThat(StartupLog.attached()).isNotNull();
        assertThat(StartupLog.attached().getLines()).anyMatch(line -> line.startsWith("liquibase."));
    }

    private Long peopleCreatedByLiquibase() {
        return context.getBean(JdbcTemplate.class).queryForObject("select count(*) from person", Long.class);
    }

    private static List<String> liquibaseConsoleLines(CapturedOutput output) {
        return output.getOut().lines()
                .filter(line -> LIQUIBASE_CONSOLE_LINE.matcher(line).find())
                .collect(Collectors.toList());
    }
}
