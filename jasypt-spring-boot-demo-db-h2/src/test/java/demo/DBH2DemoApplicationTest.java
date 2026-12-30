package demo;

import com.ulisesbocchio.jasyptspringboot.EncryptablePropertyResolver;
import demo.support.BootstrapDbExtension;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junitpioneer.jupiter.SetSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.ConfigurableEnvironment;

import java.util.List;

@ExtendWith(BootstrapDbExtension.class)
@SetSystemProperty(key = "jasypt.encryptor.password", value = "password")
@SpringBootTest(classes = DBH2DemoApplication.class)
public class DBH2DemoApplicationTest {

    @Autowired
    ConfigurableEnvironment environment;

    @Autowired
    EncryptablePropertyResolver resolver;

    @Autowired
    PersonRepository repo;


    @Test
    public void testDbPassword() {
        org.junit.jupiter.api.Assertions.assertEquals("chupacabras", environment.getProperty("spring.datasource.password"));
        org.junit.jupiter.api.Assertions.assertEquals("https://uli:chupacabras@localhost:30000", environment.getProperty("endpoint2"));
    }

    @Test
    public void testDbAccess() {
        List<Person> people = repo.findByLastName("Bocchio");
        Assertions.assertThat(people).contains(new Person("Uli", "Bocchio"), new Person("Luca", "Bocchio"), new Person("Fiorella", "Bocchio"));
    }

}
