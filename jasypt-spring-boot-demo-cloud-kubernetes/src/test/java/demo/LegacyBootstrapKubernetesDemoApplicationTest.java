package demo;

import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.server.mock.EnableKubernetesMockClient;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.test.annotation.DirtiesContext;

import java.time.Duration;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

/**
 * The same as {@link KubernetesDemoApplicationTest} for applications that still read the ConfigMap through the
 * legacy bootstrap context ({@code spring.cloud.bootstrap.enabled=true} and a {@code bootstrap.yml}) instead of
 * {@code spring.config.import=kubernetes:}. The configuration for this mode is in {@code src/test/resources}.
 */
@SpringBootTest(classes = KubernetesDemoApplication.class)
@EnableKubernetesMockClient(crud = true, https = false)
@DirtiesContext
public class LegacyBootstrapKubernetesDemoApplicationTest {

    // Set by @EnableKubernetesMockClient
    static KubernetesClient client;

    @Autowired
    DemoProperties properties;

    @Autowired
    Environment environment;

    @BeforeAll
    static void connect() {
        MockKubernetes.connect(client, Map.of(
                "spring.cloud.bootstrap.enabled", "true",
                // legacy-bootstrap.yml instead of application.yml, which imports "kubernetes:"
                "spring.config.name", "legacy-bootstrap"));
        MockKubernetes.storeSecret(client, "first secret");
    }

    @AfterAll
    static void disconnect() {
        MockKubernetes.disconnect();
    }

    @Test
    public void aChangedConfigMapIsReloadedAndDecrypted() {
        assertThat(properties.getSecret()).isEqualTo("first secret");
        assertThat(environment.getProperty("demo.secret")).isEqualTo("first secret");

        MockKubernetes.storeSecret(client, "second secret");

        await().atMost(Duration.ofSeconds(20))
                .untilAsserted(() -> assertThat(properties.getSecret()).isEqualTo("second secret"));
        assertThat(environment.getProperty("demo.secret")).isEqualTo("second secret");
    }
}
