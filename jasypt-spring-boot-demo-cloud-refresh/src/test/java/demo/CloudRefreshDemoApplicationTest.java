package demo;

import com.ulisesbocchio.jasyptspringboot.crypto.StringEncryptor;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Runs with the {@code prepub} profile, which has its own encryptor password and overrides
 * {@code demo.api-key}. The value of {@code application.yml} stays in the environment, hidden behind the
 * profile's value, and cannot be decrypted with the prepub password.
 */
@SpringBootTest(classes = CloudRefreshDemoApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("prepub")
@AutoConfigureRestTestClient
public class CloudRefreshDemoApplicationTest {

    private static final ParameterizedTypeReference<Map<String, String>> STRING_MAP = new ParameterizedTypeReference<>() {
    };
    private static final ParameterizedTypeReference<List<String>> STRING_LIST = new ParameterizedTypeReference<>() {
    };

    @TempDir
    static Path configDir;

    @Autowired
    RestTestClient restTestClient;

    @Autowired
    StringEncryptor encryptor;

    @BeforeAll
    static void configure() {
        System.setProperty("DEFAULT_ENCRYPTOR_PASSWORD", "password");
        System.setProperty("PREPUB_ENCRYPTOR_PASSWORD", "prepub-password");
        System.setProperty("demo.overrides", overrides().toString());
    }

    @AfterAll
    static void cleanUp() {
        System.clearProperty("DEFAULT_ENCRYPTOR_PASSWORD");
        System.clearProperty("PREPUB_ENCRYPTOR_PASSWORD");
        System.clearProperty("demo.overrides");
    }

    @Test
    public void theProfileValueIsDecryptedWithTheProfilePassword() {
        assertThat(demo()).containsEntry("apiKey", "prepub-api-key");
    }

    @Test
    public void refreshWorksWhileAHiddenValueCannotBeDecrypted() {
        refresh();

        assertThat(demo()).containsEntry("apiKey", "prepub-api-key");
    }

    @Test
    public void refreshPicksUpANewEncryptedValue() throws IOException {
        String greeting = "hello " + UUID.randomUUID();
        Files.writeString(overrides(), "demo.greeting: ENC(" + encryptor.encrypt(greeting) + ")\n");

        assertThat(refresh()).contains("demo.greeting");

        assertThat(demo())
                .containsEntry("greeting", greeting)
                .containsEntry("refreshScopedGreeting", greeting)
                .containsEntry("apiKey", "prepub-api-key");

        String newGreeting = "hello again " + UUID.randomUUID();
        Files.writeString(overrides(), "demo.greeting: ENC(" + encryptor.encrypt(newGreeting) + ")\n");

        assertThat(refresh()).contains("demo.greeting");

        assertThat(demo())
                .containsEntry("greeting", newGreeting)
                .containsEntry("refreshScopedGreeting", newGreeting);
    }

    private static Path overrides() {
        return configDir.resolve("overrides.yml");
    }

    private Map<String, String> demo() {
        return restTestClient.get().uri("/demo")
                .exchange()
                .expectStatus().isOk()
                .expectBody(STRING_MAP)
                .returnResult()
                .getResponseBody();
    }

    /**
     * @return the keys Spring Cloud reports as changed
     */
    private List<String> refresh() {
        return restTestClient.post().uri("/actuator/refresh")
                .exchange()
                .expectStatus().isOk()
                .expectBody(STRING_LIST)
                .returnResult()
                .getResponseBody();
    }
}
