package demo;


import com.ulisesbocchio.jasyptspringboot.annotation.EnableEncryptableProperties;
import com.ulisesbocchio.jasyptspringboot.annotation.EncryptablePropertySource;
import com.ulisesbocchio.jasyptspringboot.crypto.JasyptCompatiblePBEConfig;
import com.ulisesbocchio.jasyptspringboot.crypto.JasyptCompatiblePBEStringEncryptor;
import com.ulisesbocchio.jasyptspringboot.crypto.NoIvGenerator;
import com.ulisesbocchio.jasyptspringboot.crypto.RandomSaltGenerator;
import com.ulisesbocchio.jasyptspringboot.crypto.StringEncryptor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.ImportResource;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;

/**
 * Sample Boot application that showcases easy integration of Jasypt encryption by
 * simply adding {@literal @EnableEncryptableProperties} to any Configuration class.
 * For decryption a password is required and is set through system properties in this example,
 * but it could be passed command line argument too like this: --jasypt.encryptor.password=password
 *
 * @author Ulises Bocchio
 */
@SpringBootApplication
@PropertySource(name = "EncryptedProperties", value = "classpath:encrypted.properties")
@EncryptablePropertySource(name = "EncryptedProperties2", value = "classpath:encrypted2.properties")
@EncryptablePropertySource(name = "EncryptedProperties3", value = "classpath:encrypted3.yml")
@Import(TestConfig.class)
//Uncomment this if not using jasypt-spring-boot-starter (use jasypt-spring-boot) dependency in pom instead
@EnableEncryptableProperties
@EnableConfigurationProperties(ItemConfig.class)
@ImportResource("classpath:/testConfig.xml")
public class DemoApplication implements CommandLineRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DemoApplication.class);

    @Autowired
    ApplicationContext appCtx;

    @Value("${foo.bar}")
    String fooBar;

    public static void main(String[] args) {
        //try commenting the following line out and run the app from the command line passing the password as
        //a command line argument: java -jar target/jasypt-spring-boot-demo-0.0.1-SNAPSHOT.jar --jasypt.encryptor.password=password
        //System.setProperty("jasypt.encryptor.password", "password");
        //Enable proxy mode for intercepting encrypted properties
        //System.setProperty("jasypt.encryptor.proxyPropertySources", "true");
        new SpringApplicationBuilder().sources(DemoApplication.class).run(args);
    }

    //Uncomment this code block for custom StringEncryptor configuration
    @Bean(name = "encryptorBean")
    static public StringEncryptor stringEncryptor() {
        JasyptCompatiblePBEConfig config = new JasyptCompatiblePBEConfig();
        config.setPassword("password"); // <-- Don't do this, only for testing.
        config.setAlgorithm("PBEWithMD5AndDES");
        config.setKeyObtentionIterations(1000);
        config.setProviderName("SunJCE");
        config.setSaltGenerator(new RandomSaltGenerator());
        config.setIvGenerator(new NoIvGenerator());
        config.setStringOutputType("base64");
        return new JasyptCompatiblePBEStringEncryptor(config);
    }

    @Override
    public void run(String... args) throws Exception {
        MyService service = appCtx.getBean(MyService.class);
        LOG.info("MyService's secret: {}", service.getSecret());
        ItemConfig itemConfig = appCtx.getBean(ItemConfig.class);
        LOG.info("ItemConfig: {}", itemConfig);
        Environment env = appCtx.getEnvironment();
        LOG.info("Secret from @EncryptablePropertySource annotation: {}", env.getProperty("secret2.property"));
        LOG.info("Secret from @EncryptablePropertySource annotation and YAML File: {}", env.getProperty("secret3.property"));
        LOG.info("Secret from environment foo.bar (FOO_BAR): {}", env.getProperty("foo.bar"));
        LOG.info("Secret from environment FOO_BAR: {}", env.getProperty("FOO_BAR"));
        LOG.info("Secret from value foo.bar (FOO_BAR): {}", fooBar);
        SimpleBean simpleBean = appCtx.getBean(SimpleBean.class);
        LOG.info("XML Context SimpleBean value: {}", simpleBean.getValue());
        LOG.info("Done!");
    }
}
