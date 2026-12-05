package demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(DemoProperties.class)
public class KubernetesDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(KubernetesDemoApplication.class, args);
    }
}
