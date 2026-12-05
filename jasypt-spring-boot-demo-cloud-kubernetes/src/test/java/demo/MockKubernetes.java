package demo;

import com.ulisesbocchio.jasyptspringboot.encryptor.DefaultLazyEncryptor;
import io.fabric8.kubernetes.api.model.ConfigMap;
import io.fabric8.kubernetes.api.model.ConfigMapBuilder;
import io.fabric8.kubernetes.client.Config;
import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.dsl.NonDeletingOperation;
import org.springframework.core.env.StandardEnvironment;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Points the application at the in-memory Kubernetes API server of a test and writes the {@code demo-config}
 * ConfigMap the application reads.
 */
final class MockKubernetes {

    private static final String NAMESPACE = "demo";
    private static final Map<String, String> SYSTEM_PROPERTIES = new LinkedHashMap<>();

    private MockKubernetes() {
    }

    /**
     * System properties rather than test properties: a refresh loads the configuration again from scratch,
     * and test properties are not part of that.
     */
    static void connect(KubernetesClient client, Map<String, String> applicationProperties) {
        SYSTEM_PROPERTIES.put(Config.KUBERNETES_MASTER_SYSTEM_PROPERTY, client.getConfiguration().getMasterUrl());
        SYSTEM_PROPERTIES.put(Config.KUBERNETES_NAMESPACE_SYSTEM_PROPERTY, NAMESPACE);
        SYSTEM_PROPERTIES.put(Config.KUBERNETES_TRUST_CERT_SYSTEM_PROPERTY, "true");
        SYSTEM_PROPERTIES.put(Config.KUBERNETES_AUTH_TRYKUBECONFIG_SYSTEM_PROPERTY, "false");
        SYSTEM_PROPERTIES.put(Config.KUBERNETES_AUTH_TRYSERVICEACCOUNT_SYSTEM_PROPERTY, "false");
        SYSTEM_PROPERTIES.put(Config.KUBERNETES_HTTP2_DISABLE, "true");
        // In a cluster Spring Boot detects Kubernetes by itself
        SYSTEM_PROPERTIES.put("spring.main.cloud-platform", "KUBERNETES");
        SYSTEM_PROPERTIES.put("jasypt.encryptor.password", "password");
        SYSTEM_PROPERTIES.putAll(applicationProperties);
        SYSTEM_PROPERTIES.forEach(System::setProperty);
    }

    static void disconnect() {
        SYSTEM_PROPERTIES.keySet().forEach(System::clearProperty);
        SYSTEM_PROPERTIES.clear();
    }

    /**
     * Writes {@code demo.secret} to the ConfigMap, encrypted the way the application expects it: with the
     * encryptor that {@code jasypt.encryptor.password} gives it.
     */
    static void storeSecret(KubernetesClient client, String secret) {
        String encrypted = new DefaultLazyEncryptor(new StandardEnvironment()).encrypt(secret);
        ConfigMap configMap = new ConfigMapBuilder()
                .withNewMetadata().withName("demo-config").withNamespace(NAMESPACE).endMetadata()
                .withData(Map.of("demo.secret", "ENC(" + encrypted + ")"))
                .build();
        client.configMaps().inNamespace(NAMESPACE).resource(configMap).createOr(NonDeletingOperation::update);
    }
}
