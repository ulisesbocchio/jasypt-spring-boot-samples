package demo;

import org.springframework.boot.context.config.ConfigData;
import org.springframework.boot.context.config.ConfigDataLoader;
import org.springframework.boot.context.config.ConfigDataLoaderContext;
import org.springframework.core.env.MapPropertySource;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * {@link ConfigDataLoader} publishing properties resolved during bootstrap into the Spring {@code Environment}.
 */
public class DemoVendorConfigDataLoader
        implements ConfigDataLoader<DemoVendorConfigDataLocationResolver.DemoVendorResource> {

    @Override
    public ConfigData load(ConfigDataLoaderContext context,
                           DemoVendorConfigDataLocationResolver.DemoVendorResource resource) {
        Map<String, Object> loaded = new LinkedHashMap<>();
        if (resource.getPassword() != null) {
            loaded.put("demo.vendor.loaded.password", resource.getPassword());
        }
        if (resource.getPort() != null) {
            loaded.put("demo.vendor.loaded.port", resource.getPort());
        }
        if (resource.getTimeout() != null) {
            loaded.put("demo.vendor.loaded.timeout", resource.getTimeout().toString());
        }
        if (resource.getDsn() != null) {
            loaded.put("demo.vendor.loaded.dsn", resource.getDsn());
        }
        if (resource.getExcludedAlias() != null) {
            loaded.put("demo.vendor.loaded.excluded-alias", resource.getExcludedAlias());
        }
        return new ConfigData(List.of(new MapPropertySource("demo-vendor-" + resource.getId(), loaded)));
    }
}
