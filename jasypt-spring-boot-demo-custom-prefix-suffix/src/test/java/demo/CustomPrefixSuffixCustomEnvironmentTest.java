package demo;

import com.ulisesbocchio.jasyptspringboot.environment.StandardEncryptableEnvironment;
import org.junit.jupiter.api.Test;
import org.junitpioneer.jupiter.SetSystemProperty;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

/**
 * Starts the app the way {@link CustomPrefixSuffixDemoApplication#main(String[])} does, with a custom environment
 * that is given no detector: the prefix and suffix come from {@code application.yml}. The {@code dev} profile adds
 * {@code application-dev.yml}.
 */
@SetSystemProperty(key = "jasypt.encryptor.password", value = "password")
public class CustomPrefixSuffixCustomEnvironmentTest {

    @Test
    public void testWithTheDefaultProfile() {
        try (ConfigurableApplicationContext context = run()) {
            ConfigurableEnvironment environment = context.getEnvironment();
            assertInstanceOf(StandardEncryptableEnvironment.class, environment);
            assertArrayEquals(new String[0], environment.getActiveProfiles());
            assertSecretsAreDecrypted(context);
        }
    }

    @Test
    public void testWithAnActiveProfile() {
        try (ConfigurableApplicationContext context = run("--spring.profiles.active=dev")) {
            ConfigurableEnvironment environment = context.getEnvironment();
            assertInstanceOf(StandardEncryptableEnvironment.class, environment);
            assertArrayEquals(new String[]{"dev"}, environment.getActiveProfiles());
            assertEquals("dev", environment.getProperty("demo.profile"));
            assertSecretsAreDecrypted(context);
        }
    }

    private static ConfigurableApplicationContext run(String... args) {
        return new SpringApplicationBuilder()
                .environment(new StandardEncryptableEnvironment())
                .sources(CustomPrefixSuffixDemoApplication.class)
                .run(args);
    }

    private static void assertSecretsAreDecrypted(ConfigurableApplicationContext context) {
        ConfigurableEnvironment environment = context.getEnvironment();
        assertEquals("chupacabras", environment.getProperty("secret.property"));
        assertEquals("chupacabras", environment.getProperty("secret2.property"));
        MyService service = context.getBean(MyService.class);
        assertEquals("chupacabras", service.getSecret());
        assertEquals("chupacabras", service.getSecret2());
    }
}
