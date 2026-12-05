package demo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class DemoController {

    private final DemoProperties properties;
    private final Greeter greeter;

    public DemoController(DemoProperties properties, Greeter greeter) {
        this.properties = properties;
        this.greeter = greeter;
    }

    @GetMapping("/demo")
    public Map<String, String> demo() {
        Map<String, String> values = new LinkedHashMap<>();
        values.put("apiKey", properties.getApiKey());
        values.put("greeting", properties.getGreeting());
        values.put("refreshScopedGreeting", greeter.greeting());
        return values;
    }
}
