package demo;

import com.ulisesbocchio.jasyptspringboot.EncryptablePropertySource;
import com.ulisesbocchio.jasyptspringboot.crypto.jsb3.Jsb3Encryptor;
import com.ulisesbocchio.jasyptspringboot.crypto.jsb3.Jsb3Suite;
import com.ulisesbocchio.jasyptspringboot.crypto.jsb3.PostQuantumKeys;
import com.ulisesbocchio.jasyptspringboot.encryptor.DefaultLazyEncryptor;
import org.junit.jupiter.api.Test;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.event.ApplicationEnvironmentPreparedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.StandardEnvironment;

import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class EarlyConfigDataDemoApplicationTest {

    @Test
    void decryptsStringTypedAndEmbeddedVendorPropertiesBeforeEnvironmentPrepared() {
        StandardEnvironment keyEnv = new StandardEnvironment();
        keyEnv.getPropertySources().addFirst(new MapPropertySource("k", Map.of(
                "jasypt.encryptor.password", "bootstrap-demo-pass")));
        DefaultLazyEncryptor enc = new DefaultLazyEncryptor(keyEnv);
        String encPass = enc.encrypt("nacos-prod-secret");
        String encPort = enc.encrypt("8848");
        String encTimeout = enc.encrypt("30s");
        String encDsnSecret = enc.encrypt("p@ss${literal}");
        String encExcluded = enc.encrypt("must-stay-encrypted");

        AtomicReference<String> envPreparedPassword = new AtomicReference<>();
        AtomicReference<Integer> envPreparedPort = new AtomicReference<>();
        AtomicReference<String> envPreparedTimeout = new AtomicReference<>();
        AtomicReference<String> envPreparedDsn = new AtomicReference<>();
        AtomicReference<String> envPreparedExcludedAlias = new AtomicReference<>();

        ApplicationListener<ApplicationEnvironmentPreparedEvent> observer = event -> {
            var rawLoadedSource = event.getEnvironment().getPropertySources().get("demo-vendor-bootstrap");
            // Unwrap any EncryptablePropertySource layers added by EarlyEncryptablePropertySourcesEnvironmentPostProcessor
            // so we assert the exact values handed to DemoVendorConfigDataLoader during ConfigData loading.
            while (rawLoadedSource instanceof EncryptablePropertySource<?> wrapped) {
                rawLoadedSource = wrapped.getDelegate();
            }
            envPreparedPassword.set((String) rawLoadedSource.getProperty("demo.vendor.loaded.password"));
            envPreparedPort.set((Integer) rawLoadedSource.getProperty("demo.vendor.loaded.port"));
            envPreparedTimeout.set((String) rawLoadedSource.getProperty("demo.vendor.loaded.timeout"));
            envPreparedDsn.set((String) rawLoadedSource.getProperty("demo.vendor.loaded.dsn"));
            envPreparedExcludedAlias.set((String) rawLoadedSource.getProperty("demo.vendor.loaded.excluded-alias"));
        };

        try (ConfigurableApplicationContext ctx = new SpringApplicationBuilder(EarlyConfigDataDemoApplication.class)
                .web(WebApplicationType.NONE)
                .listeners(observer)
                .properties(
                        "spring.config.import=demo-vendor:bootstrap",
                        "jasypt.encryptor.early=${ENABLE_EARLY:true}",
                        "jasypt.encryptor.password=bootstrap-demo-pass",
                        "jasypt.encryptor.property.decrypt-embedded=true",
                        "jasypt.encryptor.property.filter.exclude-names[0]=^excluded\\..*",
                        "literal=DO_NOT_EXPAND",
                        "excluded.secret=ENC(" + encExcluded + ")",
                        "demo.vendor.password=ENC(" + encPass + ")",
                        "demo.vendor.port=ENC(" + encPort + ")",
                        "demo.vendor.timeout=ENC(" + encTimeout + ")",
                        "demo.vendor.dsn=redis://user:ENC(" + encDsnSecret + ")@localhost:6379",
                        "demo.vendor.excluded-alias=${excluded.secret}")
                .run()) {
            assertThat(envPreparedPassword.get()).isEqualTo("nacos-prod-secret");
            assertThat(envPreparedPort.get()).isEqualTo(8848);
            assertThat(envPreparedTimeout.get()).isEqualTo("PT30S");
            assertThat(envPreparedDsn.get()).isEqualTo("redis://user:p@ss${literal}@localhost:6379");
            assertThat(envPreparedExcludedAlias.get()).isEqualTo("ENC(" + encExcluded + ")");

            assertThat(ctx.getEnvironment().getProperty("demo.vendor.loaded.password")).isEqualTo("nacos-prod-secret");
            assertThat(ctx.getEnvironment().getProperty("demo.vendor.loaded.port", Integer.class)).isEqualTo(8848);
        }
    }

    @Test
    void decryptsWithJsb3LiveKeyRingDuringConfigDataBootstrap() {
        String key2025 = PostQuantumKeys.generateRawAes256KeyBase64();
        String key2026 = PostQuantumKeys.generateRawAes256KeyBase64();

        String encWithOldKey = new Jsb3Encryptor(Jsb3Encryptor.Config.builder(Jsb3Suite.XAES_256_GCM)
                .rawKeyBase64(key2025)
                .keyId("k2025")
                .build()).encrypt("rotated-bootstrap-token");

        AtomicReference<String> envPreparedPassword = new AtomicReference<>();
        ApplicationListener<ApplicationEnvironmentPreparedEvent> observer = event -> {
            var rawLoadedSource = event.getEnvironment().getPropertySources().get("demo-vendor-keyring");
            while (rawLoadedSource instanceof EncryptablePropertySource<?> wrapped) {
                rawLoadedSource = wrapped.getDelegate();
            }
            envPreparedPassword.set((String) rawLoadedSource.getProperty("demo.vendor.loaded.password"));
        };

        try (ConfigurableApplicationContext ctx = new SpringApplicationBuilder(EarlyConfigDataDemoApplication.class)
                .web(WebApplicationType.NONE)
                .listeners(observer)
                .properties(
                        "spring.config.import=demo-vendor:keyring",
                        "jasypt.encryptor.early=true",
                        "jasypt.encryptor.active-key-id=k2026",
                        "jasypt.encryptor.keys.k2025.suite=xaes-256-gcm",
                        "jasypt.encryptor.keys.k2025.gcm-secret-key-string=" + key2025,
                        "jasypt.encryptor.keys.k2026.suite=xaes-256-gcm",
                        "jasypt.encryptor.keys.k2026.gcm-secret-key-string=" + key2026,
                        "demo.vendor.password=ENC(" + encWithOldKey + ")")
                .run()) {
            assertThat(envPreparedPassword.get()).isEqualTo("rotated-bootstrap-token");
            assertThat(ctx.getEnvironment().getProperty("demo.vendor.loaded.password"))
                    .isEqualTo("rotated-bootstrap-token");
        }
    }

    @Test
    void remainsInertWhenEarlyIsFalse() {
        StandardEnvironment keyEnv = new StandardEnvironment();
        keyEnv.getPropertySources().addFirst(new MapPropertySource("k", Map.of(
                "jasypt.encryptor.password", "bootstrap-demo-pass")));
        String encPass = new DefaultLazyEncryptor(keyEnv).encrypt("should-stay-encrypted-during-bootstrap");

        AtomicReference<String> envPreparedPassword = new AtomicReference<>();
        ApplicationListener<ApplicationEnvironmentPreparedEvent> observer = event ->
                envPreparedPassword.set(event.getEnvironment().getProperty("demo.vendor.loaded.password"));

        try (ConfigurableApplicationContext ctx = new SpringApplicationBuilder(EarlyConfigDataDemoApplication.class)
                .web(WebApplicationType.NONE)
                .listeners(observer)
                .properties(
                        "spring.config.import=demo-vendor:inert",
                        "jasypt.encryptor.early=false",
                        "jasypt.encryptor.password=bootstrap-demo-pass",
                        "demo.vendor.password=ENC(" + encPass + ")")
                .run()) {
            assertThat(envPreparedPassword.get()).isEqualTo("ENC(" + encPass + ")");
            // After normal BeanFactoryPostProcessor wraps the Environment, reading the property decrypts normally
            assertThat(ctx.getEnvironment().getProperty("demo.vendor.loaded.password"))
                    .isEqualTo("should-stay-encrypted-during-bootstrap");
        }
    }
}
