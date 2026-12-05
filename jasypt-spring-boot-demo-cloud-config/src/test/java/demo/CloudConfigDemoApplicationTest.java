package demo;

import com.ulisesbocchio.jasyptspringboot.EncryptablePropertySourceConverter;
import org.jasypt.encryption.StringEncryptor;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junitpioneer.jupiter.SetEnvironmentVariable;
import org.junitpioneer.jupiter.SetSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.context.environment.EnvironmentChangeEvent;
import org.springframework.cloud.context.scope.refresh.RefreshScopeRefreshedEvent;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.PropertySource;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(classes = CloudConfigDemoApplication.class)
@SetEnvironmentVariable(key = "FOO_BAR", value = "ENC(Zp0eU2/02H0sVQYd1/vxUTtljkSox4jf12OXjDgtlkXDVbzrseOebclKpWDEtQpt)")
@SetSystemProperty(key = "jasypt.encryptor.password", value = "password")
public class CloudConfigDemoApplicationTest {

    @Autowired
    ConfigurableEnvironment environment;

    @Autowired
    StringEncryptor encryptor;

    @Autowired
    ApplicationContext applicationContext;


    @Test
    public void testIndirectProperties() {
        Assertions.assertEquals("https://uli:chupacabras@localhost:30000", environment.getProperty("endpoint"));
    }

    @Test
    public void decryptEncript() {
        System.out.println(encryptor.encrypt("config-server"));
        Assertions.assertEquals(encryptor.decrypt("KGZcJ4sOAIkok71H68aVZegjPkX8fAgEZhaBZhOsduYgF+m4vGZt0m74XS/N6Ixm"), "chupacabras");
    }

    @Test
    public void scopeRefresh() {
        Map<String, Object> map = new HashMap<>();
        map.put("testPropertyThatWillChange", "ENC(GCTqetEAAnS76Ty4Zi17Qya2So5XBppNQfUu3tDHBj6VBmBRe97ybGfOVH8de51sOXXAiCysWL7WJhTEO1s3OQ==)");
        MapPropertySource ps = new MapPropertySource("refreshtest", map);
        EncryptablePropertySourceConverter propertyConverter = applicationContext.getBean(EncryptablePropertySourceConverter.class);
        PropertySource<?> eps = propertyConverter.makeEncryptable(ps);
        environment.getPropertySources().addLast(eps);
        Assertions.assertEquals("theValueYouWantToEncrypt", environment.getProperty("testPropertyThatWillChange"));
        map.put("testPropertyThatWillChange", "ENC(97/2VGo+h+alIluwML3y6yl2q1DZIjyrpEw2q8sTDEub5UWosDx/gV5uU0NCZ/zjNSKUOnjah6DiIBs2SehZlA==)");
        // change at the value level now reflects immediately due to new caching strategy
        // Assertions.assertEquals("theValueYouWantToEncrypt", environment.getProperty("testPropertyThatWillChange"));
        // Assertions.assertEquals("theNewValueYouWantToEncrypt", environment.getProperty("testPropertyThatWillChange"));
        applicationContext.publishEvent(new RefreshScopeRefreshedEvent());
        Assertions.assertEquals("theNewValueYouWantToEncrypt", environment.getProperty("testPropertyThatWillChange"));
        environment.getPropertySources().remove("refreshtest");
        Assertions.assertNull(environment.getProperty("testPropertyThatWillChange"));
    }

    @Test
    public void environmentChanged() {
        Map<String, Object> map = new HashMap<>();
        map.put("testPropertyThatWillChange", "ENC(GCTqetEAAnS76Ty4Zi17Qya2So5XBppNQfUu3tDHBj6VBmBRe97ybGfOVH8de51sOXXAiCysWL7WJhTEO1s3OQ==)");
        MapPropertySource ps = new MapPropertySource("refreshtest", map);
        EncryptablePropertySourceConverter propertyConverter = applicationContext.getBean(EncryptablePropertySourceConverter.class);
        PropertySource<?> eps = propertyConverter.makeEncryptable(ps);
        environment.getPropertySources().addLast(eps);
        Assertions.assertEquals("theValueYouWantToEncrypt", environment.getProperty("testPropertyThatWillChange"));
        environment.getPropertySources().replace("refreshtest", ps);
        map.put("testPropertyThatWillChange", "ENC(97/2VGo+h+alIluwML3y6yl2q1DZIjyrpEw2q8sTDEub5UWosDx/gV5uU0NCZ/zjNSKUOnjah6DiIBs2SehZlA==)");
        Assertions.assertEquals("ENC(97/2VGo+h+alIluwML3y6yl2q1DZIjyrpEw2q8sTDEub5UWosDx/gV5uU0NCZ/zjNSKUOnjah6DiIBs2SehZlA==)", environment.getProperty("testPropertyThatWillChange"));
        applicationContext.publishEvent(new EnvironmentChangeEvent(Collections.emptySet()));
        Assertions.assertEquals("theNewValueYouWantToEncrypt", environment.getProperty("testPropertyThatWillChange"));
        environment.getPropertySources().remove("refreshtest");
        Assertions.assertNull(environment.getProperty("testPropertyThatWillChange"));
    }

    @Test
    public void environmentChangedWithScope() {
        Map<String, Object> map = new HashMap<>();
        map.put("testPropertyThatWillChange", "ENC(GCTqetEAAnS76Ty4Zi17Qya2So5XBppNQfUu3tDHBj6VBmBRe97ybGfOVH8de51sOXXAiCysWL7WJhTEO1s3OQ==)");
        MapPropertySource ps = new MapPropertySource("refreshtest", map);
        EncryptablePropertySourceConverter propertyConverter = applicationContext.getBean(EncryptablePropertySourceConverter.class);
        PropertySource<?> eps = propertyConverter.makeEncryptable(ps);
        environment.getPropertySources().addLast(eps);
        Assertions.assertEquals("theValueYouWantToEncrypt", environment.getProperty("testPropertyThatWillChange"));
        environment.getPropertySources().replace("refreshtest", ps);
        map.put("testPropertyThatWillChange", "ENC(97/2VGo+h+alIluwML3y6yl2q1DZIjyrpEw2q8sTDEub5UWosDx/gV5uU0NCZ/zjNSKUOnjah6DiIBs2SehZlA==)");
        Assertions.assertEquals("ENC(97/2VGo+h+alIluwML3y6yl2q1DZIjyrpEw2q8sTDEub5UWosDx/gV5uU0NCZ/zjNSKUOnjah6DiIBs2SehZlA==)", environment.getProperty("testPropertyThatWillChange"));
        applicationContext.publishEvent(new RefreshScopeRefreshedEvent());
        Assertions.assertEquals("theNewValueYouWantToEncrypt", environment.getProperty("testPropertyThatWillChange"));
        environment.getPropertySources().remove("refreshtest");
        Assertions.assertNull(environment.getProperty("testPropertyThatWillChange"));
    }

    @Test
    public void testEncryptedEnvironmentVariable() {
        assertEquals("chupacabras", environment.getProperty("FOO_BAR"));
        assertEquals("chupacabras", environment.getProperty("foo.bar"));
    }
}
