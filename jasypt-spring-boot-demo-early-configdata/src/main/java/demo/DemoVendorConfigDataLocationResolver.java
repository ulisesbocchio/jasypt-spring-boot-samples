package demo;

import org.springframework.boot.context.config.ConfigDataLocation;
import org.springframework.boot.context.config.ConfigDataLocationResolver;
import org.springframework.boot.context.config.ConfigDataLocationResolverContext;
import org.springframework.boot.context.config.ConfigDataResource;
import org.springframework.boot.context.properties.bind.BindHandler;
import org.springframework.boot.context.properties.bind.Bindable;

import java.time.Duration;
import java.util.List;
import java.util.Objects;

/**
 * Representative vendor {@link ConfigDataLocationResolver} (modelling Nacos, Consul, or Vault)
 * that resolves {@code spring.config.import=demo-vendor:<id>} using the {@link BindHandler}
 * registered by {@code EarlyEncryptablePropertiesBootstrapRegistryInitializer}.
 */
public class DemoVendorConfigDataLocationResolver
        implements ConfigDataLocationResolver<DemoVendorConfigDataLocationResolver.DemoVendorResource> {

    public static final String PREFIX = "demo-vendor:";

    @Override
    public boolean isResolvable(ConfigDataLocationResolverContext context, ConfigDataLocation location) {
        return location.hasPrefix(PREFIX);
    }

    @Override
    public List<DemoVendorResource> resolve(ConfigDataLocationResolverContext context, ConfigDataLocation location) {
        BindHandler bindHandler = context.getBootstrapContext().isRegistered(BindHandler.class)
                ? context.getBootstrapContext().get(BindHandler.class)
                : BindHandler.DEFAULT;
        DemoVendorBootstrapProps bound = context.getBinder()
                .bind("demo.vendor", Bindable.of(DemoVendorBootstrapProps.class), bindHandler)
                .orElseGet(DemoVendorBootstrapProps::new);
        return List.of(new DemoVendorResource(
                location.getNonPrefixedValue(PREFIX),
                bound.getPassword(),
                bound.getPort(),
                bound.getTimeout(),
                bound.getDsn(),
                bound.getExcludedAlias()));
    }

    public static class DemoVendorBootstrapProps {
        private String password;
        private Integer port;
        private Duration timeout;
        private String dsn;
        private String excludedAlias;

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public Integer getPort() {
            return port;
        }

        public void setPort(Integer port) {
            this.port = port;
        }

        public Duration getTimeout() {
            return timeout;
        }

        public void setTimeout(Duration timeout) {
            this.timeout = timeout;
        }

        public String getDsn() {
            return dsn;
        }

        public void setDsn(String dsn) {
            this.dsn = dsn;
        }

        public String getExcludedAlias() {
            return excludedAlias;
        }

        public void setExcludedAlias(String excludedAlias) {
            this.excludedAlias = excludedAlias;
        }
    }

    public static final class DemoVendorResource extends ConfigDataResource {
        private final String id;
        private final String password;
        private final Integer port;
        private final Duration timeout;
        private final String dsn;
        private final String excludedAlias;

        DemoVendorResource(String id, String password, Integer port, Duration timeout,
                           String dsn, String excludedAlias) {
            this.id = id;
            this.password = password;
            this.port = port;
            this.timeout = timeout;
            this.dsn = dsn;
            this.excludedAlias = excludedAlias;
        }

        public String getId() {
            return id;
        }

        public String getPassword() {
            return password;
        }

        public Integer getPort() {
            return port;
        }

        public Duration getTimeout() {
            return timeout;
        }

        public String getDsn() {
            return dsn;
        }

        public String getExcludedAlias() {
            return excludedAlias;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof DemoVendorResource that)) {
                return false;
            }
            return Objects.equals(id, that.id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }
}
