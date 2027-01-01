package demo;

import com.ulisesbocchio.jasyptspringboot.crypto.StringEncryptor;
import com.ulisesbocchio.jasyptspringboot.encryptor.SimpleAsymmetricConfig;
import com.ulisesbocchio.jasyptspringboot.encryptor.SimpleAsymmetricStringEncryptor;
import com.ulisesbocchio.jasyptspringboot.encryptor.SimpleGCMByteEncryptor;
import com.ulisesbocchio.jasyptspringboot.encryptor.SimpleGCMConfig;
import com.ulisesbocchio.jasyptspringboot.encryptor.SimpleGCMStringEncryptor;
import org.junit.jupiter.api.Test;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.server.context.WebServerApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.crypto.KeyGenerator;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Base64;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Application-level integration tests verifying:
 * <ul>
 *     <li>Real HTTP {@code GET /actuator/env} and {@code GET /actuator/configprops} sanitization under
 *     {@code show-values=ALWAYS}</li>
 *     <li>{@code jasypt.encryptor.cache-mode=NONE} and {@code cache-mode=TTL}</li>
 *     <li>{@code jasypt.encryptor.quantum-safe-only=true} and {@code gcm-min-key-bits=256}</li>
 *     <li>{@code jasypt.encryptor.asymmetric-reject-v1-hybrid=true}</li>
 * </ul>
 */
class ActuatorHygieneDemoApplicationTest {

    @Test
    void realHttpActuatorEndpointsMaskEncryptedPropertiesAliasesAndJasyptConfigWhileAppDecrypts() throws Exception {
        String key = SimpleGCMByteEncryptor.generateBase64EncodedSecretKey();
        SimpleGCMConfig cfg = new SimpleGCMConfig();
        cfg.setSecretKey(key);
        SimpleGCMStringEncryptor encryptor = new SimpleGCMStringEncryptor(cfg);

        String dsnSecret = "https://user:live-stripe-dsn-999@payments.example.test/v1";
        String aliasSecret = "https://internal-vault-endpoint-777.example.test";
        String dsnCipher = encryptor.encrypt(dsnSecret);
        String aliasCipher = encryptor.encrypt(aliasSecret);

        try (ConfigurableApplicationContext ctx = new SpringApplicationBuilder(ActuatorHygieneDemoApplication.class)
                .web(WebApplicationType.SERVLET)
                .properties(
                        "server.port=0",
                        "jasypt.encryptor.gcm-secret-key-string=" + key,
                        "management.endpoints.web.exposure.include=env,configprops",
                        "management.endpoint.env.show-values=ALWAYS",
                        "management.endpoint.configprops.show-values=ALWAYS",
                        "upstream.target=ENC(" + aliasCipher + ")",
                        "demo.hygiene.stripe-dsn=ENC(" + dsnCipher + ")",
                        "demo.hygiene.alias-endpoint=${upstream.target}",
                        "demo.hygiene.public-label=visible-demo-banner"
                )
                .run()) {

            // Application beans still receive decrypted plaintext
            DemoHygieneProperties bound = ctx.getBean(DemoHygieneProperties.class);
            assertThat(bound.getStripeDsn()).isEqualTo(dsnSecret);
            assertThat(bound.getAliasEndpoint()).isEqualTo(aliasSecret);
            assertThat(bound.getPublicLabel()).isEqualTo("visible-demo-banner");

            int port = ((WebServerApplicationContext) ctx).getWebServer().getPort();
            HttpClient http = HttpClient.newHttpClient();

            HttpResponse<String> envResp = http.send(
                    HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/actuator/env")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertThat(envResp.statusCode()).isEqualTo(200);
            assertThat(envResp.body())
                    .contains("visible-demo-banner")
                    .contains("******")
                    .doesNotContain(dsnSecret)
                    .doesNotContain(aliasSecret)
                    .doesNotContain(key);

            HttpResponse<String> configPropsResp = http.send(
                    HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/actuator/configprops")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertThat(configPropsResp.statusCode()).isEqualTo(200);
            assertThat(configPropsResp.body())
                    .contains("visible-demo-banner")
                    .contains("******")
                    .doesNotContain(dsnSecret)
                    .doesNotContain(aliasSecret)
                    .doesNotContain(key);
        }
    }

    @Test
    void supportsCacheModeNoneAndCacheModeTtl() throws Exception {
        // 1. cache-mode=NONE: zero heap retention — decrypts on every lookup
        try (ConfigurableApplicationContext ctx = new SpringApplicationBuilder(
                ActuatorHygieneDemoApplication.class, CountingEncryptorConfig.class)
                .web(WebApplicationType.NONE)
                .properties(
                        "jasypt.encryptor.cache-mode=NONE",
                        "demo.hygiene.stripe-dsn=ENC(ephemeral)"
                )
                .run()) {
            AtomicInteger calls = ctx.getBean(AtomicInteger.class);
            int before = calls.get();
            String first = ctx.getEnvironment().getProperty("demo.hygiene.stripe-dsn");
            String second = ctx.getEnvironment().getProperty("demo.hygiene.stripe-dsn");
            assertThat(first).isNotEqualTo(second);
            assertThat(calls.get()).isEqualTo(before + 2);
        }

        // 2. cache-mode=TTL: caches within TTL window and re-decrypts after expiry
        try (ConfigurableApplicationContext ctx = new SpringApplicationBuilder(
                ActuatorHygieneDemoApplication.class, CountingEncryptorConfig.class)
                .web(WebApplicationType.NONE)
                .properties(
                        "jasypt.encryptor.cache-mode=TTL",
                        "jasypt.encryptor.cache-ttl=300ms",
                        "demo.hygiene.stripe-dsn=ENC(ttl-secret)"
                )
                .run()) {
            String first = ctx.getEnvironment().getProperty("demo.hygiene.stripe-dsn");
            String cached = ctx.getEnvironment().getProperty("demo.hygiene.stripe-dsn");
            assertThat(cached).isEqualTo(first);

            Thread.sleep(400L);
            String refreshed = ctx.getEnvironment().getProperty("demo.hygiene.stripe-dsn");
            assertThat(refreshed).isNotEqualTo(first);
        }
    }

    @Test
    void quantumSafeOnlyAndMinKeyBitsGuardrailsEnforce256BitSymmetricAndRejectWeakOrRsaModes() throws Exception {
        // 1. 256-bit AES-GCM succeeds under quantum-safe-only=true + gcm-min-key-bits=256
        String key256 = SimpleGCMByteEncryptor.generateBase64EncodedSecretKey();
        SimpleGCMConfig cfg256 = new SimpleGCMConfig();
        cfg256.setSecretKey(key256);
        String ct256 = new SimpleGCMStringEncryptor(cfg256).encrypt("pq-safe-256bit-secret");

        try (ConfigurableApplicationContext ctx = new SpringApplicationBuilder(ActuatorHygieneDemoApplication.class)
                .web(WebApplicationType.NONE)
                .properties(
                        "jasypt.encryptor.gcm-secret-key-string=" + key256,
                        "jasypt.encryptor.gcm-min-key-bits=256",
                        "jasypt.encryptor.quantum-safe-only=true",
                        "demo.hygiene.stripe-dsn=ENC(" + ct256 + ")"
                )
                .run()) {
            assertThat(ctx.getBean(DemoHygieneProperties.class).getStripeDsn()).isEqualTo("pq-safe-256bit-secret");
        }

        // 2. 128-bit raw AES key is rejected by quantum-safe-only=true / gcm-min-key-bits=256
        KeyGenerator kg128 = KeyGenerator.getInstance("AES");
        kg128.init(128);
        String key128 = Base64.getEncoder().encodeToString(kg128.generateKey().getEncoded());

        assertThatThrownBy(() -> new SpringApplicationBuilder(ActuatorHygieneDemoApplication.class)
                .web(WebApplicationType.NONE)
                .properties(
                        "jasypt.encryptor.gcm-secret-key-string=" + key128,
                        "jasypt.encryptor.gcm-min-key-bits=256",
                        "jasypt.encryptor.quantum-safe-only=true",
                        "demo.hygiene.stripe-dsn=ENC(unused)"
                )
                .run())
                .hasStackTraceContaining("256");

        // 3. Classical RSA is rejected when quantum-safe-only=true
        KeyPair rsa = generateRsa2048();
        String rsaPrivateDer = Base64.getEncoder().encodeToString(rsa.getPrivate().getEncoded());

        assertThatThrownBy(() -> new SpringApplicationBuilder(ActuatorHygieneDemoApplication.class)
                .web(WebApplicationType.NONE)
                .properties(
                        "jasypt.encryptor.private-key-string=" + rsaPrivateDer,
                        "jasypt.encryptor.private-key-format=DER",
                        "jasypt.encryptor.quantum-safe-only=true",
                        "demo.hygiene.stripe-dsn=ENC(unused)"
                )
                .run())
                .hasStackTraceContaining("quantum-safe-only");
    }

    @Test
    void asymmetricRejectV1HybridBlocksLegacyV1AndAcceptsAuthenticatedV2() throws Exception {
        KeyPair rsa = generateRsa2048();
        String rsaPublicDer = Base64.getEncoder().encodeToString(rsa.getPublic().getEncoded());
        String rsaPrivateDer = Base64.getEncoder().encodeToString(rsa.getPrivate().getEncoded());

        SimpleAsymmetricConfig v1Cfg = new SimpleAsymmetricConfig();
        v1Cfg.setPublicKey(rsaPublicDer);
        v1Cfg.setHybrid(true);
        v1Cfg.setHybridAuthenticatedEnvelope(false);
        String v1Cipher = new SimpleAsymmetricStringEncryptor(v1Cfg).encrypt("legacy-v1-hybrid-secret");

        SimpleAsymmetricConfig v2Cfg = new SimpleAsymmetricConfig();
        v2Cfg.setPublicKey(rsaPublicDer);
        v2Cfg.setHybrid(true);
        v2Cfg.setHybridAuthenticatedEnvelope(true);
        String v2Cipher = new SimpleAsymmetricStringEncryptor(v2Cfg).encrypt("authenticated-v2-hybrid-secret");

        try (ConfigurableApplicationContext ctx = new SpringApplicationBuilder(ActuatorHygieneDemoApplication.class)
                .web(WebApplicationType.NONE)
                .properties(
                        "jasypt.encryptor.private-key-string=" + rsaPrivateDer,
                        "jasypt.encryptor.private-key-format=DER",
                        "jasypt.encryptor.asymmetric-reject-v1-hybrid=true",
                        "demo.hygiene.stripe-dsn=ENC(" + v2Cipher + ")",
                        "demo.hygiene.legacy-v1=ENC(" + v1Cipher + ")"
                )
                .run()) {
            // v2 authenticated hybrid decrypts cleanly
            assertThat(ctx.getBean(DemoHygieneProperties.class).getStripeDsn())
                    .isEqualTo("authenticated-v2-hybrid-secret");
            // v1 unauthenticated 128-bit hybrid is rejected
            assertThatThrownBy(() -> ctx.getEnvironment().getProperty("demo.hygiene.legacy-v1"))
                    .hasStackTraceContaining("v1");
        }
    }

    private static KeyPair generateRsa2048() throws Exception {
        KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
        kpg.initialize(2048);
        return kpg.generateKeyPair();
    }

    @Configuration(proxyBeanMethods = false)
    static class CountingEncryptorConfig {
        @Bean
        AtomicInteger decryptCounter() {
            return new AtomicInteger();
        }

        @Bean("jasyptStringEncryptor")
        StringEncryptor countingEncryptor(AtomicInteger decryptCounter) {
            return new StringEncryptor() {
                @Override
                public String encrypt(String message) {
                    return message;
                }

                @Override
                public String decrypt(String encryptedMessage) {
                    return encryptedMessage + "-call-" + decryptCounter.incrementAndGet();
                }
            };
        }
    }
}
