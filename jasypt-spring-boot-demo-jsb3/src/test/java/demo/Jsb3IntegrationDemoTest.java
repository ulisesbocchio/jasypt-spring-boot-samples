package demo;

import com.ulisesbocchio.jasyptspringboot.crypto.StringEncryptor;
import com.ulisesbocchio.jasyptspringboot.crypto.inspect.CiphertextFormat;
import com.ulisesbocchio.jasyptspringboot.crypto.inspect.CiphertextInspection;
import com.ulisesbocchio.jasyptspringboot.crypto.inspect.CiphertextInspector;
import com.ulisesbocchio.jasyptspringboot.crypto.inspect.InspectedProperty;
import com.ulisesbocchio.jasyptspringboot.crypto.jsb3.Jsb3Encryptor;
import com.ulisesbocchio.jasyptspringboot.crypto.jsb3.Jsb3Suite;
import com.ulisesbocchio.jasyptspringboot.crypto.jsb3.PostQuantumKeys;
import com.ulisesbocchio.jasyptspringboot.encryptor.DefaultLazyEncryptor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.StandardEnvironment;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class Jsb3IntegrationDemoTest {

    @Test
    void xaes256GcmWithKeyIdAndQuantumSafeOnly() {
        String rawKey = PostQuantumKeys.generateRawAes256KeyBase64();
        Jsb3Encryptor writer = new Jsb3Encryptor(Jsb3Encryptor.Config.builder(Jsb3Suite.XAES_256_GCM)
                .rawKeyBase64(rawKey)
                .keyId("k-xaes-2026")
                .build());

        String encToken = writer.encrypt("synthetic-xaes-api-token");
        String encDb = writer.encrypt("synthetic-xaes-db-pass");

        CiphertextInspection inspected = CiphertextInspector.inspect("ENC(" + encToken + ")");
        assertThat(inspected.format()).isEqualTo(CiphertextFormat.JSB_V3_XAES_256_GCM);
        assertThat(inspected.keyId()).isEqualTo("k-xaes-2026");
        assertThat(inspected.authenticated()).isTrue();
        assertThat(inspected.quantumSafe()).isTrue();

        try (ConfigurableApplicationContext ctx = startContext(Map.of(
                "jasypt.encryptor.suite", "xaes-256-gcm",
                "jasypt.encryptor.key-id", "k-xaes-2026",
                "jasypt.encryptor.gcm-secret-key-string", rawKey,
                "jasypt.encryptor.quantum-safe-only", "true",
                "demo.jsb3.api-token", "ENC(" + encToken + ")",
                "demo.jsb3.db-password", "ENC(" + encDb + ")"
        ))) {
            DemoJsb3Properties props = ctx.getBean(DemoJsb3Properties.class);
            Jsb3DemoApplication.SecretConsumer consumer = ctx.getBean(Jsb3DemoApplication.SecretConsumer.class);

            assertThat(props.getApiToken()).isEqualTo("synthetic-xaes-api-token");
            assertThat(props.getDbPassword()).isEqualTo("synthetic-xaes-db-pass");
            assertThat(consumer.getApiToken()).isEqualTo("synthetic-xaes-api-token");
            assertThat(consumer.getDbPassword()).isEqualTo("synthetic-xaes-db-pass");
        }
    }

    @Test
    void argon2idXaes256GcmWithCustomWorkFactorAndDosCeiling() {
        Jsb3Encryptor writer = new Jsb3Encryptor(Jsb3Encryptor.Config.builder(Jsb3Suite.ARGON2ID_XAES_256_GCM)
                .password("synthetic-argon2-passphrase")
                .keyId("argon-k1")
                .argon2MemoryKiB(1024)
                .argon2Iterations(1)
                .argon2Parallelism(1)
                .build());

        String encToken = writer.encrypt("synthetic-argon2-token");
        String encDb = writer.encrypt("synthetic-argon2-db-pass");

        // Ciphertext requiring 8192 KiB exceeds the consumer's configured max-memory-kib=4096 ceiling
        Jsb3Encryptor highMemWriter = new Jsb3Encryptor(Jsb3Encryptor.Config.builder(Jsb3Suite.ARGON2ID_XAES_256_GCM)
                .password("synthetic-argon2-passphrase")
                .keyId("argon-k1")
                .argon2MemoryKiB(8192)
                .argon2Iterations(1)
                .argon2Parallelism(1)
                .build());
        String encOverCeiling = highMemWriter.encrypt("should-be-rejected-by-dos-ceiling");

        CiphertextInspection inspected = CiphertextInspector.inspect(encToken);
        assertThat(inspected.format()).isEqualTo(CiphertextFormat.JSB_V3_ARGON2ID_XAES_256_GCM);
        assertThat(inspected.keyId()).isEqualTo("argon-k1");
        assertThat(inspected.kdfAlgorithm()).containsIgnoringCase("Argon2id");
        assertThat(inspected.quantumSafe()).isTrue();

        try (ConfigurableApplicationContext ctx = startContext(Map.of(
                "jasypt.encryptor.suite", "argon2id-xaes-256-gcm",
                "jasypt.encryptor.key-id", "argon-k1",
                "jasypt.encryptor.password", "synthetic-argon2-passphrase",
                "jasypt.encryptor.argon2.memory-kib", "1024",
                "jasypt.encryptor.argon2.iterations", "1",
                "jasypt.encryptor.argon2.parallelism", "1",
                "jasypt.encryptor.argon2.max-memory-kib", "4096",
                "demo.jsb3.api-token", "ENC(" + encToken + ")",
                "demo.jsb3.db-password", "ENC(" + encDb + ")",
                "demo.jsb3.over-ceiling", "ENC(" + encOverCeiling + ")"
        ))) {
            DemoJsb3Properties props = ctx.getBean(DemoJsb3Properties.class);
            assertThat(props.getApiToken()).isEqualTo("synthetic-argon2-token");
            assertThat(props.getDbPassword()).isEqualTo("synthetic-argon2-db-pass");
            assertThatThrownBy(() -> ctx.getEnvironment().getProperty("demo.jsb3.over-ceiling"))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Argon2id memoryKiB 8192")
                    .hasMessageContaining("4096");
        }
    }

    @Test
    void liveMultiKeyRotationRingWithLegacyJsb2Fallback() {
        String key2025 = PostQuantumKeys.generateRawAes256KeyBase64();
        String key2026 = PostQuantumKeys.generateRawAes256KeyBase64();

        String enc2025 = new Jsb3Encryptor(Jsb3Encryptor.Config.builder(Jsb3Suite.XAES_256_GCM)
                .rawKeyBase64(key2025)
                .keyId("k2025")
                .build()).encrypt("rotated-from-2025");

        String enc2026 = new Jsb3Encryptor(Jsb3Encryptor.Config.builder(Jsb3Suite.XAES_256_GCM)
                .rawKeyBase64(key2026)
                .keyId("k2026")
                .build()).encrypt("fresh-from-2026");

        // Legacy JSB\x02 password-mode ciphertext (7.0 default)
        StandardEnvironment legacyEnv = new StandardEnvironment();
        legacyEnv.getPropertySources().addFirst(new MapPropertySource("legacy", Map.of(
                "jasypt.encryptor.password", "legacy-fallback-pass",
                "jasypt.encryptor.key-obtention-iterations", "1000")));
        String encLegacy = new DefaultLazyEncryptor(legacyEnv).encrypt("legacy-jsb2-secret");
        assertThat(CiphertextInspector.inspect(encLegacy).format()).isEqualTo(CiphertextFormat.JSB_V2_AES_256_GCM);

        try (ConfigurableApplicationContext ctx = startContext(Map.ofEntries(
                Map.entry("jasypt.encryptor.active-key-id", "k2026"),
                Map.entry("jasypt.encryptor.keys.k2025.suite", "xaes-256-gcm"),
                Map.entry("jasypt.encryptor.keys.k2025.gcm-secret-key-string", key2025),
                Map.entry("jasypt.encryptor.keys.k2026.suite", "xaes-256-gcm"),
                Map.entry("jasypt.encryptor.keys.k2026.gcm-secret-key-string", key2026),
                // Top-level legacy fallback settings for non-JSB3 ciphertexts
                Map.entry("jasypt.encryptor.password", "legacy-fallback-pass"),
                Map.entry("jasypt.encryptor.key-obtention-iterations", "1000"),
                Map.entry("demo.jsb3.api-token", "ENC(" + enc2025 + ")"),
                Map.entry("demo.jsb3.db-password", "ENC(" + enc2026 + ")"),
                Map.entry("demo.jsb3.legacy-secret", "ENC(" + encLegacy + ")")
        ))) {
            DemoJsb3Properties props = ctx.getBean(DemoJsb3Properties.class);
            StringEncryptor bean = ctx.getBean(StringEncryptor.class);

            assertThat(props.getApiToken()).isEqualTo("rotated-from-2025");
            assertThat(props.getDbPassword()).isEqualTo("fresh-from-2026");
            assertThat(props.getLegacySecret()).isEqualTo("legacy-jsb2-secret");

            // New encryptions use the active key ID (k2026)
            String newlyEncrypted = bean.encrypt("newly-minted");
            CiphertextInspection freshMeta = CiphertextInspector.inspect(newlyEncrypted);
            assertThat(freshMeta.format()).isEqualTo(CiphertextFormat.JSB_V3_XAES_256_GCM);
            assertThat(freshMeta.keyId()).isEqualTo("k2026");
            assertThat(bean.decrypt(newlyEncrypted)).isEqualTo("newly-minted");
        }
    }

    @ParameterizedTest
    @EnumSource(value = Jsb3Suite.class, names = {
            "ML_KEM_1024_AES_256_GCM",
            "X25519_ML_KEM_768_AES_256_GCM",
            "P384_ML_KEM_1024_AES_256_GCM"
    })
    void postQuantumAndHybridKemSuitesWithQuantumSafeOnlyAndCbom(Jsb3Suite suite) {
        PostQuantumKeys.GeneratedKeyPair kp = PostQuantumKeys.generateKeyPair(suite, null);

        // Encrypt using public key ONLY (no private key needed by CI/operators)
        Jsb3Encryptor pubOnlyWriter = new Jsb3Encryptor(Jsb3Encryptor.Config.builder(suite)
                .pqPublicKey(kp.publicKeyPem())
                .keyId("pq-" + suite.cliName())
                .build());

        String encToken = pubOnlyWriter.encrypt("pq-secret-token-" + suite.cliName());
        String encDb = pubOnlyWriter.encrypt("pq-secret-db-" + suite.cliName());

        // Zero-key CycloneDX 1.6 CBOM audit
        String yamlSnippet = "demo:\n  jsb3:\n    api-token: ENC(" + encToken + ")\n";
        List<InspectedProperty> items = CiphertextInspector.inspectText("application.yml", yamlSnippet, "ENC(", ")");
        assertThat(items).hasSize(1);
        CiphertextFormat expectedFormat = switch (suite) {
            case ML_KEM_1024_AES_256_GCM -> CiphertextFormat.JSB_V3_ML_KEM_1024;
            case X25519_ML_KEM_768_AES_256_GCM -> CiphertextFormat.JSB_V3_X25519_ML_KEM_768;
            case P384_ML_KEM_1024_AES_256_GCM -> CiphertextFormat.JSB_V3_P384_ML_KEM_1024;
            default -> throw new IllegalStateException("Unexpected PQ suite: " + suite);
        };
        assertThat(items.get(0).inspection().format()).isEqualTo(expectedFormat);
        assertThat(items.get(0).inspection().quantumSafe()).isTrue();
        assertThat(items.get(0).inspection().keyId()).isEqualTo("pq-" + suite.cliName());

        String cbom = CiphertextInspector.formatCbomJson(items, "7.2.1");
        assertThat(cbom).contains("\"bomFormat\": \"CycloneDX\"");
        assertThat(cbom).contains("\"specVersion\": \"1.6\"");
        assertThat(cbom).contains(suite.displayName());

        // Application decrypts using private key ONLY under quantum-safe-only=true
        try (ConfigurableApplicationContext ctx = startContext(Map.of(
                "jasypt.encryptor.suite", suite.cliName(),
                "jasypt.encryptor.pq-private-key-string", kp.privateKeyPem(),
                "jasypt.encryptor.quantum-safe-only", "true",
                "demo.jsb3.api-token", "ENC(" + encToken + ")",
                "demo.jsb3.db-password", "ENC(" + encDb + ")"
        ))) {
            DemoJsb3Properties props = ctx.getBean(DemoJsb3Properties.class);
            Jsb3DemoApplication.SecretConsumer consumer = ctx.getBean(Jsb3DemoApplication.SecretConsumer.class);

            assertThat(props.getApiToken()).isEqualTo("pq-secret-token-" + suite.cliName());
            assertThat(props.getDbPassword()).isEqualTo("pq-secret-db-" + suite.cliName());
            assertThat(consumer.getApiToken()).isEqualTo("pq-secret-token-" + suite.cliName());
        }
    }

    @Test
    void twoTierWrappedDekUnderPostQuantumHybridMaster() {
        PostQuantumKeys.GeneratedKeyPair kp = PostQuantumKeys.generateKeyPair(
                Jsb3Suite.P384_ML_KEM_1024_AES_256_GCM, null);
        String rawDek = PostQuantumKeys.generateRawAes256KeyBase64();

        // Wrap the 256-bit DEK once with the PQ-T hybrid public key
        Jsb3Encryptor masterWriter = new Jsb3Encryptor(Jsb3Encryptor.Config.builder(Jsb3Suite.P384_ML_KEM_1024_AES_256_GCM)
                .pqPublicKey(kp.publicKeyPem())
                .keyId("master-p384-mlkem")
                .build());
        String wrappedDek = "ENC(" + masterWriter.encrypt(rawDek) + ")";

        // Encrypt individual properties compactly with the shared DEK (XAES-256-GCM)
        Jsb3Encryptor dekWriter = new Jsb3Encryptor(Jsb3Encryptor.Config.builder(Jsb3Suite.XAES_256_GCM)
                .rawKeyBase64(rawDek)
                .keyId("dek-v1")
                .build());
        String encToken = dekWriter.encrypt("compact-wrapped-dek-token");
        String encDb = dekWriter.encrypt("compact-wrapped-dek-db");

        // Compact XAES-256-GCM ciphertext is orders of magnitude shorter than raw per-property PQ KEM ciphertexts
        assertThat(encToken.length()).isLessThan(200);

        try (ConfigurableApplicationContext ctx = startContext(Map.of(
                "jasypt.encryptor.suite", "p384-ml-kem-1024",
                "jasypt.encryptor.pq-private-key-string", kp.privateKeyPem(),
                "jasypt.encryptor.wrapped-dek", wrappedDek,
                "jasypt.encryptor.key-id", "dek-v1",
                "jasypt.encryptor.quantum-safe-only", "true",
                "demo.jsb3.api-token", "ENC(" + encToken + ")",
                "demo.jsb3.db-password", "ENC(" + encDb + ")"
        ))) {
            DemoJsb3Properties props = ctx.getBean(DemoJsb3Properties.class);
            assertThat(props.getApiToken()).isEqualTo("compact-wrapped-dek-token");
            assertThat(props.getDbPassword()).isEqualTo("compact-wrapped-dek-db");
        }
    }

    private static ConfigurableApplicationContext startContext(Map<String, Object> props) {
        return new SpringApplicationBuilder(Jsb3DemoApplication.class)
                .web(WebApplicationType.NONE)
                .initializers(ctx -> ctx.getEnvironment().getPropertySources()
                        .addFirst(new MapPropertySource("jsb3TestOverrides", props)))
                .run();
    }
}
