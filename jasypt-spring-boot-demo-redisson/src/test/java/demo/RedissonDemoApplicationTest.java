package demo;

import org.junit.jupiter.api.Test;
import org.junitpioneer.jupiter.SetSystemProperty;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.redisson.spring.starter.RedissonProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SetSystemProperty(key = "jasypt.encryptor.password", value = "password")
@SpringBootTest(classes = RedissonDemoApplication.class)
class RedissonDemoApplicationTest {

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private RedissonProperties redissonProperties;

    @Test
    void redissonAutoConfigurationConsumesDecryptedEmbeddedFragmentsFromMultilineConfig() {
        Config config = redissonClient.getConfig();

        assertThat(config.useSingleServer().getAddress()).isEqualTo("redis://127.0.0.1:6379");
        assertThat(config.getUsername()).isEqualTo("redis-demo-user");
        assertThat(config.getPassword()).isEqualTo("redis-demo-pass");

        assertThat(redissonProperties.getConfig())
                .contains("username: redis-demo-user\n")
                .contains("password: redis-demo-pass\n")
                .contains("singleServerConfig:\n")
                .doesNotContain("ENC(");
    }
}
