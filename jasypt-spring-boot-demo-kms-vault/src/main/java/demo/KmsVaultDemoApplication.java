package demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * Sample application demonstrating unified {@code JSB\x03} ({@code 0x20}) Cloud KMS and HashiCorp Vault Transit
 * envelope encryption across all four optional {@code 7.3.0+} starters:
 * <ul>
 *     <li>{@code jasypt-spring-boot-vault-transit} (pure JDK 17 {@code HttpClient})</li>
 *     <li>{@code jasypt-spring-boot-kms-aws} (AWS SDK v2 KMS)</li>
 *     <li>{@code jasypt-spring-boot-kms-gcp} (Google Cloud KMS)</li>
 *     <li>{@code jasypt-spring-boot-kms-azure} (Azure Key Vault with versioned key rotation)</li>
 * </ul>
 */
@SpringBootApplication
@EnableConfigurationProperties(DemoKmsProperties.class)
public class KmsVaultDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(KmsVaultDemoApplication.class, args);
    }
}
