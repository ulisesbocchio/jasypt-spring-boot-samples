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
 * Runs the app against an in-memory Kubernetes API server. The {@code demo-config} ConfigMap holds an encrypted
 * property; the test changes it and waits for Spring Cloud Kubernetes to notice and refresh the application.
 */
@SpringBootTest(classes = KubernetesDemoApplication.class, properties = "spring.cloud.kubernetes.reload.period=500ms")
@EnableKubernetesMockClient(crud = true, https = false)
@DirtiesContext
public class KubernetesDemoApplicationTest {

    // Set by @EnableKubernetesMockClient
    static KubernetesClient client;

    @Autowired
    DemoProperties properties;

    @Autowired
    Environment environment;

    @BeforeAll
    static void connect() {
        MockKubernetes.connect(client, Map.of());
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
