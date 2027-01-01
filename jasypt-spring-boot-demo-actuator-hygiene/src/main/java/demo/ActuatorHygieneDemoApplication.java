package demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * Sample web + Actuator application demonstrating {@code jasypt-spring-boot} {@code 7.1+} operational security
 * features:
 * <ul>
 *     <li>Automatic Actuator {@code /actuator/env} and {@code /actuator/configprops} sanitization for {@code ENC(...)}
 *     properties (regardless of property name), placeholder aliases, and {@code jasypt.encryptor.*} settings</li>
 *     <li>Bounded decryption caching ({@code cache-mode=NONE} and {@code cache-mode=TTL})</li>
 *     <li>Strict policy guardrails ({@code quantum-safe-only=true}, {@code gcm-min-key-bits=256},
 *     {@code asymmetric-reject-v1-hybrid=true})</li>
 * </ul>
 */
@SpringBootApplication
@EnableConfigurationProperties(DemoHygieneProperties.class)
public class ActuatorHygieneDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(ActuatorHygieneDemoApplication.class, args);
    }
}
