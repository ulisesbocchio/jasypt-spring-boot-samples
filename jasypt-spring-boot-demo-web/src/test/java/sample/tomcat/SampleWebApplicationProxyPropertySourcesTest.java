package sample.tomcat;

import com.ulisesbocchio.jasyptspringboot.EncryptablePropertySource;
import org.junit.jupiter.api.Test;
import org.junitpioneer.jupiter.SetSystemProperty;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.PropertiesPropertySource;
import org.springframework.core.env.PropertySource;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The same web application with {@code jasypt.encryptor.proxy-property-sources=true}: the property sources keep
 * their own class and are proxied to decrypt, instead of being replaced by wrappers.
 */
@SetSystemProperty(key = "jasypt.encryptor.password", value = "password")
@SpringBootTest(classes = SampleWebApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "jasypt.encryptor.proxy-property-sources=true")
@AutoConfigureRestTestClient
public class SampleWebApplicationProxyPropertySourcesTest {

    @Autowired
    RestTestClient restTestClient;

    @Autowired
    ConfigurableEnvironment environment;

    @Test
    public void testHome() {
        restTestClient.get().uri("/")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class).isEqualTo("Hello, Secret Property: chupacabras");
    }

    @Test
    public void testPropertySourcesAreProxied() {
        PropertySource<?> systemProperties = environment.getPropertySources().get(StandardEnvironment.SYSTEM_PROPERTIES_PROPERTY_SOURCE_NAME);
        assertTrue(AopUtils.isAopProxy(systemProperties));
        assertInstanceOf(PropertiesPropertySource.class, systemProperties);
        assertInstanceOf(EncryptablePropertySource.class, systemProperties);
    }
}
