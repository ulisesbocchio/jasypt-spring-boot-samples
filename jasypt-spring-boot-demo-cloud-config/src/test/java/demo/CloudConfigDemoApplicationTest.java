package demo;

import com.ulisesbocchio.jasyptspringboot.EncryptablePropertySourceConverter;
import com.ulisesbocchio.jasyptspringboot.crypto.StringEncryptor;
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
@SetEnvironmentVariable(key = "FOO_BAR", value = "ENC(SlNCAgAJJ8CqWfeuFqv9yhYVI9R+my6zt1Dqi2fOqELNgFMIHvfA04QRIynd1uLlfgCNW3npZMU4H+3AskcH)")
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
        Assertions.assertEquals(encryptor.decrypt("SlNCAgAJJ8BqAhcyAsjYk2ladPnKE03ldJeKXJrO6cp20/s7b9Sb1mRrSKPabsSbo24PrZs1Qp/O/gjxBmgy"), "chupacabras");
    }

    @Test
    public void scopeRefresh() {
        Map<String, Object> map = new HashMap<>();
        map.put("testPropertyThatWillChange", "ENC(SlNCAgAJJ8CFI7V/uV5mk3sXMb/atCMYaQhTTXQVA2RsYuQ2rPibPOqZDPQw+A+EUAk0AdlwAHGOxftzlk16Cv+nYjzw67PNj+YENA==)");
        MapPropertySource ps = new MapPropertySource("refreshtest", map);
        EncryptablePropertySourceConverter propertyConverter = applicationContext.getBean(EncryptablePropertySourceConverter.class);
        PropertySource<?> eps = propertyConverter.makeEncryptable(ps);
        environment.getPropertySources().addLast(eps);
        Assertions.assertEquals("theValueYouWantToEncrypt", environment.getProperty("testPropertyThatWillChange"));
        map.put("testPropertyThatWillChange", "ENC(SlNCAgAJJ8CQt52kZeWgO/VWW96TDlaJ1NWpG/w5gJG4P3s3nOes5xQnfpqsIp5GVDWhSGStxu81JAuKaDyZJt3HroW3UkASZUGy0A653Q==)");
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
        map.put("testPropertyThatWillChange", "ENC(SlNCAgAJJ8CFI7V/uV5mk3sXMb/atCMYaQhTTXQVA2RsYuQ2rPibPOqZDPQw+A+EUAk0AdlwAHGOxftzlk16Cv+nYjzw67PNj+YENA==)");
        MapPropertySource ps = new MapPropertySource("refreshtest", map);
        EncryptablePropertySourceConverter propertyConverter = applicationContext.getBean(EncryptablePropertySourceConverter.class);
        PropertySource<?> eps = propertyConverter.makeEncryptable(ps);
        environment.getPropertySources().addLast(eps);
        Assertions.assertEquals("theValueYouWantToEncrypt", environment.getProperty("testPropertyThatWillChange"));
        environment.getPropertySources().replace("refreshtest", ps);
        map.put("testPropertyThatWillChange", "ENC(SlNCAgAJJ8CQt52kZeWgO/VWW96TDlaJ1NWpG/w5gJG4P3s3nOes5xQnfpqsIp5GVDWhSGStxu81JAuKaDyZJt3HroW3UkASZUGy0A653Q==)");
        Assertions.assertEquals("ENC(SlNCAgAJJ8CQt52kZeWgO/VWW96TDlaJ1NWpG/w5gJG4P3s3nOes5xQnfpqsIp5GVDWhSGStxu81JAuKaDyZJt3HroW3UkASZUGy0A653Q==)", environment.getProperty("testPropertyThatWillChange"));
        applicationContext.publishEvent(new EnvironmentChangeEvent(Collections.emptySet()));
        Assertions.assertEquals("theNewValueYouWantToEncrypt", environment.getProperty("testPropertyThatWillChange"));
        environment.getPropertySources().remove("refreshtest");
        Assertions.assertNull(environment.getProperty("testPropertyThatWillChange"));
    }

    @Test
    public void environmentChangedWithScope() {
        Map<String, Object> map = new HashMap<>();
        map.put("testPropertyThatWillChange", "ENC(SlNCAgAJJ8CFI7V/uV5mk3sXMb/atCMYaQhTTXQVA2RsYuQ2rPibPOqZDPQw+A+EUAk0AdlwAHGOxftzlk16Cv+nYjzw67PNj+YENA==)");
        MapPropertySource ps = new MapPropertySource("refreshtest", map);
        EncryptablePropertySourceConverter propertyConverter = applicationContext.getBean(EncryptablePropertySourceConverter.class);
        PropertySource<?> eps = propertyConverter.makeEncryptable(ps);
        environment.getPropertySources().addLast(eps);
        Assertions.assertEquals("theValueYouWantToEncrypt", environment.getProperty("testPropertyThatWillChange"));
        environment.getPropertySources().replace("refreshtest", ps);
        map.put("testPropertyThatWillChange", "ENC(SlNCAgAJJ8CQt52kZeWgO/VWW96TDlaJ1NWpG/w5gJG4P3s3nOes5xQnfpqsIp5GVDWhSGStxu81JAuKaDyZJt3HroW3UkASZUGy0A653Q==)");
        Assertions.assertEquals("ENC(SlNCAgAJJ8CQt52kZeWgO/VWW96TDlaJ1NWpG/w5gJG4P3s3nOes5xQnfpqsIp5GVDWhSGStxu81JAuKaDyZJt3HroW3UkASZUGy0A653Q==)", environment.getProperty("testPropertyThatWillChange"));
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
