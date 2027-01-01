package demo;

import com.azure.security.keyvault.keys.cryptography.CryptographyClient;
import com.azure.security.keyvault.keys.cryptography.models.KeyWrapAlgorithm;
import com.azure.security.keyvault.keys.cryptography.models.UnwrapResult;
import com.azure.security.keyvault.keys.cryptography.models.WrapResult;
import com.google.cloud.kms.v1.DecryptRequest;
import com.google.cloud.kms.v1.DecryptResponse;
import com.google.cloud.kms.v1.EncryptRequest;
import com.google.cloud.kms.v1.EncryptResponse;
import com.google.cloud.kms.v1.KeyManagementServiceClient;
import com.google.protobuf.ByteString;
import com.sun.net.httpserver.HttpServer;
import com.ulisesbocchio.jasyptspringboot.crypto.StringEncryptor;
import com.ulisesbocchio.jasyptspringboot.crypto.inspect.CiphertextFormat;
import com.ulisesbocchio.jasyptspringboot.crypto.inspect.CiphertextInspection;
import com.ulisesbocchio.jasyptspringboot.crypto.inspect.CiphertextInspector;
import com.ulisesbocchio.jasyptspringboot.crypto.inspect.InspectedProperty;
import com.ulisesbocchio.jasyptspringboot.crypto.kms.KmsEnvelopeEncryptor;
import com.ulisesbocchio.jasyptspringboot.encryptor.WrappedDekStringEncryptor;
import com.ulisesbocchio.jasyptspringboot.kms.aws.AwsKmsKeyWrapper;
import com.ulisesbocchio.jasyptspringboot.kms.azure.AzureKmsKeyWrapper;
import com.ulisesbocchio.jasyptspringboot.kms.azure.AzureVersionedClientResolver;
import com.ulisesbocchio.jasyptspringboot.kms.gcp.GcpKmsKeyWrapper;
import com.ulisesbocchio.jasyptspringboot.vault.transit.HttpVaultTransitClient;
import com.ulisesbocchio.jasyptspringboot.vault.transit.VaultTransitKeyWrapper;
import com.ulisesbocchio.jasyptspringboot.vault.transit.VaultTransitProperties;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.kms.KmsClient;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Application-level integration tests verifying all four {@code 7.3.0+} Cloud KMS / Vault Transit starters
 * running inside real Spring Boot contexts, including:
 * <ul>
 *     <li>HashiCorp Vault Transit over real loopback HTTP (direct {@code JSB\x03 0x20} + two-tier {@code wrapped-dek} + CBOM)</li>
 *     <li>AWS KMS with {@code key-id} pinning, {@code encryption-context}, and two-tier {@code wrapped-dek}</li>
 *     <li>Google Cloud KMS with {@code additional-authenticated-data}</li>
 *     <li>Azure Key Vault with versionless {@code key-identifier} and {@link AzureVersionedClientResolver} rotation</li>
 * </ul>
 */
class KmsVaultDemoApplicationTest {

    @Test
    void vaultTransitDirectEnvelopeTwoTierWrappedDekAndCbomOverLoopbackHttp() throws IOException {
        AtomicReference<String> seenToken = new AtomicReference<>();
        AtomicReference<String> seenNamespace = new AtomicReference<>();
        AtomicInteger decryptCalls = new AtomicInteger();

        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        try {
            server.createContext("/v1/transit/encrypt/demo-key", exchange -> {
                seenToken.set(exchange.getRequestHeaders().getFirst("X-Vault-Token"));
                seenNamespace.set(exchange.getRequestHeaders().getFirst("X-Vault-Namespace"));
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                String b64Plain = extractJsonStringField(body, "plaintext");
                byte[] raw = Base64.getDecoder().decode(b64Plain);
                String vaultCt = "vault:v1:" + Base64.getEncoder().encodeToString(xor(raw, (byte) 0x3A));
                byte[] resp = ("{\"data\":{\"ciphertext\":\"" + vaultCt + "\"}}").getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(200, resp.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(resp);
                }
            });
            server.createContext("/v1/transit/decrypt/demo-key", exchange -> {
                decryptCalls.incrementAndGet();
                seenToken.set(exchange.getRequestHeaders().getFirst("X-Vault-Token"));
                seenNamespace.set(exchange.getRequestHeaders().getFirst("X-Vault-Namespace"));
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                String vaultCt = extractJsonStringField(body, "ciphertext");
                String b64Cipher = vaultCt.substring("vault:v1:".length());
                byte[] raw = xor(Base64.getDecoder().decode(b64Cipher), (byte) 0x3A);
                String b64Plain = Base64.getEncoder().encodeToString(raw);
                byte[] resp = ("{\"data\":{\"plaintext\":\"" + b64Plain + "\"}}").getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(200, resp.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(resp);
                }
            });
            server.start();
            String baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();

            VaultTransitProperties writerProps = new VaultTransitProperties();
            writerProps.setUri(baseUrl);
            writerProps.setToken("s.synthetic-demo-token");
            writerProps.setNamespace("payments");
            writerProps.setKeyName("demo-key");

            KmsEnvelopeEncryptor directWriter = new KmsEnvelopeEncryptor(KmsEnvelopeEncryptor.Config
                    .builder(new VaultTransitKeyWrapper(new HttpVaultTransitClient(writerProps)))
                    .keyId("vault-2026-q4")
                    .build());
            String directCipher = directWriter.encrypt("vault-direct-api-key");

            CiphertextInspection directInfo = CiphertextInspector.inspect(directCipher);
            assertThat(directInfo.format()).isEqualTo(CiphertextFormat.JSB_V3_KMS_ENVELOPE);
            assertThat(directInfo.algorithm()).isEqualTo("KMS-Envelope(vault-transit)+XAES-256-GCM");

            List<InspectedProperty> scanned = CiphertextInspector.inspectText(
                    "application.yml", "demo.kms.api-key: ENC(" + directCipher + ")\n", "ENC(", ")");
            String cbom = CiphertextInspector.formatCbomJson(scanned, "7.3.0");
            assertThat(cbom)
                    .contains("\"bomFormat\": \"CycloneDX\"")
                    .contains("KMS-Envelope(vault-transit)+XAES-256-GCM")
                    .contains("vault-2026-q4");

            // 1. Direct KMS envelope mode
            try (ConfigurableApplicationContext ctx = new SpringApplicationBuilder(KmsVaultDemoApplication.class)
                    .web(WebApplicationType.NONE)
                    .properties(
                            "jasypt.encryptor.kms.vault.uri=" + baseUrl,
                            "jasypt.encryptor.kms.vault.token=s.synthetic-demo-token",
                            "jasypt.encryptor.kms.vault.namespace=payments",
                            "jasypt.encryptor.kms.vault.key-name=demo-key",
                            "jasypt.encryptor.kms.vault.key-alias-id=vault-2026-q4",
                            "demo.kms.api-key=ENC(" + directCipher + ")"
                    )
                    .run()) {
                assertThat(ctx.getBean(DemoKmsProperties.class).getApiKey()).isEqualTo("vault-direct-api-key");
                assertThat(seenToken.get()).isEqualTo("s.synthetic-demo-token");
                assertThat(seenNamespace.get()).isEqualTo("payments");
            }

            // 2. Two-tier wrapped-dek mode: Vault Transit is called only ONCE at startup to unwrap the DEK
            String wrappedDek = WrappedDekStringEncryptor.wrapNewDek(directWriter);
            WrappedDekStringEncryptor dekWriter = new WrappedDekStringEncryptor(
                    directWriter, wrappedDek, "vault-dek-1", null);
            String ct1 = dekWriter.encrypt("two-tier-secret-one");
            String ct2 = dekWriter.encrypt("two-tier-secret-two");
            decryptCalls.set(0);

            try (ConfigurableApplicationContext ctx = new SpringApplicationBuilder(KmsVaultDemoApplication.class)
                    .web(WebApplicationType.NONE)
                    .properties(
                            "jasypt.encryptor.kms.vault.uri=" + baseUrl,
                            "jasypt.encryptor.kms.vault.token=s.synthetic-demo-token",
                            "jasypt.encryptor.kms.vault.namespace=payments",
                            "jasypt.encryptor.kms.vault.key-name=demo-key",
                            "jasypt.encryptor.key-id=vault-dek-1",
                            "jasypt.encryptor.wrapped-dek=" + wrappedDek,
                            "demo.kms.api-key=ENC(" + ct1 + ")",
                            "demo.kms.rotated-secret=ENC(" + ct2 + ")"
                    )
                    .run()) {
                assertThat(ctx.getBean("jasyptStringEncryptor", StringEncryptor.class))
                        .isInstanceOf(WrappedDekStringEncryptor.class);
                DemoKmsProperties bound = ctx.getBean(DemoKmsProperties.class);
                assertThat(bound.getApiKey()).isEqualTo("two-tier-secret-one");
                assertThat(bound.getRotatedSecret()).isEqualTo("two-tier-secret-two");
                assertThat(decryptCalls.get()).isEqualTo(1);
            }
        } finally {
            server.stop(0);
        }
    }

    @Test
    void awsKmsPinsKeyIdAndEncryptionContextInRealBootContext() {
        String keyArn = "arn:aws:kms:us-east-1:111122223333:key/demo-app-key";
        KmsClient kmsClient = mock(KmsClient.class);
        when(kmsClient.encrypt(any(software.amazon.awssdk.services.kms.model.EncryptRequest.class))).thenAnswer(inv -> {
            byte[] in = inv.<software.amazon.awssdk.services.kms.model.EncryptRequest>getArgument(0)
                    .plaintext().asByteArray();
            return software.amazon.awssdk.services.kms.model.EncryptResponse.builder()
                    .ciphertextBlob(SdkBytes.fromByteArray(xor(in, (byte) 0x42)))
                    .build();
        });
        when(kmsClient.decrypt(any(software.amazon.awssdk.services.kms.model.DecryptRequest.class))).thenAnswer(inv -> {
            byte[] in = inv.<software.amazon.awssdk.services.kms.model.DecryptRequest>getArgument(0)
                    .ciphertextBlob().asByteArray();
            return software.amazon.awssdk.services.kms.model.DecryptResponse.builder()
                    .plaintext(SdkBytes.fromByteArray(xor(in, (byte) 0x42)))
                    .build();
        });

        KmsEnvelopeEncryptor writer = new KmsEnvelopeEncryptor(KmsEnvelopeEncryptor.Config
                .builder(new AwsKmsKeyWrapper(kmsClient, keyArn, Map.of("service", "billing", "env", "prod")))
                .keyId("aws-billing-1")
                .build());
        String cipher = writer.encrypt("aws-kms-bound-secret");

        AwsClientHolder.client = kmsClient;
        try (ConfigurableApplicationContext ctx = new SpringApplicationBuilder(
                KmsVaultDemoApplication.class, AwsClientHolder.class)
                .web(WebApplicationType.NONE)
                .properties(
                        "jasypt.encryptor.kms.aws.key-id=" + keyArn,
                        "jasypt.encryptor.kms.aws.key-alias-id=aws-billing-1",
                        "jasypt.encryptor.kms.aws.encryption-context.service=billing",
                        "jasypt.encryptor.kms.aws.encryption-context.env=prod",
                        "demo.kms.api-key=ENC(" + cipher + ")"
                )
                .run()) {
            assertThat(ctx.getBean(DemoKmsProperties.class).getApiKey()).isEqualTo("aws-kms-bound-secret");

            ArgumentCaptor<software.amazon.awssdk.services.kms.model.DecryptRequest> captor =
                    ArgumentCaptor.forClass(software.amazon.awssdk.services.kms.model.DecryptRequest.class);
            verify(kmsClient).decrypt(captor.capture());
            assertThat(captor.getValue().keyId()).isEqualTo(keyArn);
            assertThat(captor.getValue().encryptionContext())
                    .containsEntry("service", "billing")
                    .containsEntry("env", "prod");
        } finally {
            AwsClientHolder.client = null;
        }
    }

    @Test
    void gcpKmsVerifiesAdditionalAuthenticatedDataInRealBootContext() {
        String keyName = "projects/demo-proj/locations/global/keyRings/app-ring/cryptoKeys/app-key";
        KeyManagementServiceClient gcpClient = mock(KeyManagementServiceClient.class);
        when(gcpClient.encrypt(any(EncryptRequest.class))).thenAnswer(inv -> {
            byte[] in = inv.<EncryptRequest>getArgument(0).getPlaintext().toByteArray();
            return EncryptResponse.newBuilder().setCiphertext(ByteString.copyFrom(xor(in, (byte) 0x55))).build();
        });
        when(gcpClient.decrypt(any(DecryptRequest.class))).thenAnswer(inv -> {
            byte[] in = inv.<DecryptRequest>getArgument(0).getCiphertext().toByteArray();
            return DecryptResponse.newBuilder().setPlaintext(ByteString.copyFrom(xor(in, (byte) 0x55))).build();
        });

        KmsEnvelopeEncryptor writer = new KmsEnvelopeEncryptor(KmsEnvelopeEncryptor.Config
                .builder(new GcpKmsKeyWrapper(gcpClient, keyName, "tenant-eu-west"))
                .keyId("gcp-eu-1")
                .build());
        String cipher = writer.encrypt("gcp-kms-bound-secret");

        GcpClientHolder.client = gcpClient;
        try (ConfigurableApplicationContext ctx = new SpringApplicationBuilder(
                KmsVaultDemoApplication.class, GcpClientHolder.class)
                .web(WebApplicationType.NONE)
                .properties(
                        "jasypt.encryptor.kms.gcp.key-resource-name=" + keyName,
                        "jasypt.encryptor.kms.gcp.additional-authenticated-data=tenant-eu-west",
                        "jasypt.encryptor.kms.gcp.key-alias-id=gcp-eu-1",
                        "demo.kms.api-key=ENC(" + cipher + ")"
                )
                .run()) {
            assertThat(ctx.getBean(DemoKmsProperties.class).getApiKey()).isEqualTo("gcp-kms-bound-secret");

            ArgumentCaptor<DecryptRequest> captor = ArgumentCaptor.forClass(DecryptRequest.class);
            verify(gcpClient).decrypt(captor.capture());
            assertThat(captor.getValue().getName()).isEqualTo(keyName);
            assertThat(captor.getValue().getAdditionalAuthenticatedData().toStringUtf8()).isEqualTo("tenant-eu-west");
        } finally {
            GcpClientHolder.client = null;
        }
    }

    @Test
    void azureKeyVaultDecryptsRotatedVersionsUnderVersionlessIdentifier() {
        String versionlessId = "https://demo-vault.vault.azure.net/keys/app-key";
        String v1Id = versionlessId + "/version1";
        String v2Id = versionlessId + "/version2";

        CryptographyClient v1Client = mockXorAzureClient((byte) 0x19, v1Id);
        CryptographyClient v2Client = mockXorAzureClient((byte) 0x2B, v2Id);

        KmsEnvelopeEncryptor v1Writer = new KmsEnvelopeEncryptor(
                new AzureKmsKeyWrapper(v1Client, KeyWrapAlgorithm.RSA_OAEP_256, versionlessId, null));
        KmsEnvelopeEncryptor v2Writer = new KmsEnvelopeEncryptor(
                new AzureKmsKeyWrapper(v2Client, KeyWrapAlgorithm.RSA_OAEP_256, versionlessId, null));

        String ctV1 = v1Writer.encrypt("azure-v1-rotated-secret");
        String ctV2 = v2Writer.encrypt("azure-v2-current-secret");

        AzureClientHolder.primaryClient = v2Client;
        AzureClientHolder.resolver = id -> v1Id.equals(id) ? v1Client : v2Client;
        try (ConfigurableApplicationContext ctx = new SpringApplicationBuilder(
                KmsVaultDemoApplication.class, AzureClientHolder.class)
                .web(WebApplicationType.NONE)
                .properties(
                        "jasypt.encryptor.kms.azure.key-identifier=" + versionlessId,
                        "jasypt.encryptor.kms.azure.wrap-algorithm=RSA-OAEP-256",
                        "demo.kms.api-key=ENC(" + ctV2 + ")",
                        "demo.kms.rotated-secret=ENC(" + ctV1 + ")"
                )
                .run()) {
            DemoKmsProperties bound = ctx.getBean(DemoKmsProperties.class);
            assertThat(bound.getApiKey()).isEqualTo("azure-v2-current-secret");
            assertThat(bound.getRotatedSecret()).isEqualTo("azure-v1-rotated-secret");

            verify(v1Client).unwrapKey(eq(KeyWrapAlgorithm.RSA_OAEP_256), any(byte[].class));
            verify(v2Client).unwrapKey(eq(KeyWrapAlgorithm.RSA_OAEP_256), any(byte[].class));
        } finally {
            AzureClientHolder.primaryClient = null;
            AzureClientHolder.resolver = null;
        }
    }

    @Configuration(proxyBeanMethods = false)
    static class AwsClientHolder {
        static KmsClient client;

        @Bean
        KmsClient kmsClient() {
            return client;
        }
    }

    @Configuration(proxyBeanMethods = false)
    static class GcpClientHolder {
        static KeyManagementServiceClient client;

        @Bean
        KeyManagementServiceClient gcpKmsClient() {
            return client;
        }
    }

    @Configuration(proxyBeanMethods = false)
    static class AzureClientHolder {
        static CryptographyClient primaryClient;
        static AzureVersionedClientResolver resolver;

        @Bean
        CryptographyClient cryptographyClient() {
            return primaryClient;
        }

        @Bean
        AzureVersionedClientResolver azureVersionedClientResolver() {
            return resolver;
        }
    }

    private static CryptographyClient mockXorAzureClient(byte mask, String returnedKeyId) {
        CryptographyClient client = mock(CryptographyClient.class);
        when(client.wrapKey(any(KeyWrapAlgorithm.class), any(byte[].class))).thenAnswer(inv -> {
            KeyWrapAlgorithm alg = inv.getArgument(0);
            byte[] in = inv.getArgument(1);
            return new WrapResult(xor(in, mask), alg, returnedKeyId);
        });
        when(client.unwrapKey(any(KeyWrapAlgorithm.class), any(byte[].class))).thenAnswer(inv -> {
            KeyWrapAlgorithm alg = inv.getArgument(0);
            byte[] in = inv.getArgument(1);
            return new UnwrapResult(xor(in, mask), alg, returnedKeyId);
        });
        return client;
    }

    private static String extractJsonStringField(String json, String fieldName) {
        String needle = "\"" + fieldName + "\"";
        int keyIdx = json.indexOf(needle);
        int colon = json.indexOf(':', keyIdx + needle.length());
        int start = json.indexOf('"', colon + 1) + 1;
        int end = json.indexOf('"', start);
        return json.substring(start, end);
    }

    private static byte[] xor(byte[] data, byte mask) {
        byte[] out = new byte[data.length];
        for (int i = 0; i < data.length; i++) {
            out[i] = (byte) (data[i] ^ mask);
        }
        return out;
    }
}
